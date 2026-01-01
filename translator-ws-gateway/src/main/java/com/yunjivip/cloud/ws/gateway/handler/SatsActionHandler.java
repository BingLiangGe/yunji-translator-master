package com.yunjivip.cloud.ws.gateway.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.*;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.Assert;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.provider.microsfot.config.MicrosoftConfig;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.AsrComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.cache.SatsCache;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCache;
import com.yunjivip.cloud.ws.gateway.consumer.business.SatsBusinessConsumer;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.SatsRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.SatsChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 流式ATS: ASR -> TT > TTS
 *
 * @author snh
 * @description: TODO
 * @date 2021/9/10
 */
@Slf4j
@Service
public class SatsActionHandler implements ActionHandler {

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private SatsCache satsCache;

    @Autowired
    private SessionCache sessionCache;

    @Autowired
    private AsrComponent asrComponent;

    @Autowired
    private MonitorCache monitorCache;

    @Autowired
    private SatsBusinessConsumer satsBusinessConsumer;

    @Autowired
    private MicrosoftConfig microsoftConfig;

    @Override
    public void messageHandler(Session session, String message) {
        SatsRequest request = JSON.parseObject(message, SatsRequest.class);
        FlagEnum flag = FlagEnum.getFlag(request.getFlag());
        // 检查参数
        checkParams(flag, request);

        // 初始化asr请求
        if (FlagEnum.START.equals(flag)) {
            SatsChannelSelectorVO vo;
            //DCL 防止重复请求
            if (satsCache.hasSeq(request.getSeq())) {
                throw new BusinessException(ResponseStatus.LOCKED);
            }
            synchronized (request.getSeq()) {
                if (satsCache.hasSeq(request.getSeq())) {
                    throw new BusinessException(ResponseStatus.LOCKED);
                }
                String sid = SnowFlake.nextStrId();
                request.setSid(sid);
                log.info("[SATS -> START] -> sid:{}, seq:{} -> 请求数据：{}", sid, request.getSeq(), request.toJSONString());
                // 第三方选举
                vo = channelSelectorService.satsChannelSelector(request.getFrom(), request.getTo(),
                        request.getAuto(), request.getFlow(), request.getDetectMode(), request.getAsrFormat(),
                        request.getExtraParams(), request.getTtsFormat(), request.getSeq(), session);
                // 保存通道选择结果
                satsCache.put(sid, session, request, vo);
            }
            TransMonitorRecordVO recordVO = new TransMonitorRecordVO();
            recordVO.setTag(session.getTag());
            recordVO.setSeq(request.getSeq());
            recordVO.setFromId(request.getFrom());
            recordVO.setToId(request.getTo());
            recordVO.setAction(request.getAction());
            recordVO.setStatus(0);
            JSONObject channels = new JSONObject();
            channels.put("ASR", vo.getAsr().getTranslator().name());
            channels.put("TT", vo.getTt().getTranslator().name());
            channels.put("TTS", vo.getTts().getTranslator().name());
            recordVO.setChannels(channels.toJSONString());
            monitorCache.put(request.getSeq(), recordVO);
            // 向第三方发送start报文
            asrComponent.start(WsApiCodeEnum.SATS, request.getSid(), vo.getAsr());
            // 微软TTS模型预热
            if (vo.getTts() != null && vo.getTts().getTranslator() == TranslatorNameEnum.MICROSOFT
                    && microsoftConfig.getTts().isPreload()) {
                satsBusinessConsumer.preloadTts(request.getSid());
            }
        }

        if (FlagEnum.DOING.equals(flag)) {
            SatsRequest satsRequest = satsCache.getRequest(session.id().asLongText());
            if (null == satsRequest) {
                return;
            }
            // doing阶段， 开启关闭tts, 更换声音
            satsRequest.setSound(request.getSound());
            satsRequest.setTtEnable(request.getTtEnable());
            satsRequest.setTtsEnable(request.getTtsEnable());
            log.info("[SATS -> DOING] -> sid:{}, seq:{} -> 请求数据：{}", satsRequest.getSid(), request.getSeq(), satsRequest.toJSONString());
        }

        // 发送asr结束请求
        if (FlagEnum.END.equals(flag)) {
            SatsRequest satsRequest = satsCache.getRequest(session.id().asLongText());
            if (null == satsRequest) {
                return;
            }
            log.info("[SATS -> END] -> sid:{}, seq:{} -> 请求数据：{}", satsRequest.getSid(), request.getSeq(), satsRequest.toJSONString());
            SatsChannelSelectorVO vo = satsCache.getChannelSelectVO(satsRequest.getSid());
            // 向第三方发送end报文
            if (null != vo) {
                sessionCache.moveStashCache(satsRequest.getSid()); // 转移到暂存区
                asrComponent.end(WsApiCodeEnum.SATS, satsRequest.getSid(), vo.getAsr());
            }
        }
    }

    @Override
    public void binaryHandler(String sid, ByteBuf byteBuf) {
//        log.info("[SATS -> Doing] -> sid：{},上送字节长度：{}",sid,bytes.length);
        // 如果已经start初始化好了之后,字节流数组上送给第三方
        asrComponent.doing(sid, byteBuf, satsCache.getChannelSelectVO(sid).getAsr());
        satsCache.refresh(sid);
    }

    /**
     * 参数校验
     *
     * @param flag    步骤
     * @param request 请求参数
     */
    private void checkParams(FlagEnum flag, SatsRequest request) {
        if (FlagEnum.START.equals(flag)) {
            AudioFormatEnum.getEnum(request.getAsrFormat());
            AudioFormatEnum.getEnum(request.getTtsFormat());
            Assert.check(request.getFrom() == null || request.getFrom() == 0, ResponseStatus.BAD_REQUEST, "参数错误：from，不能为空或者0");
            Assert.check(request.getTo() == null || request.getTo() == 0, ResponseStatus.BAD_REQUEST, "参数错误：to，不能为空或者0");
            Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }
        if (FlagEnum.END.equals(flag)) {
            Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }
    }
}
