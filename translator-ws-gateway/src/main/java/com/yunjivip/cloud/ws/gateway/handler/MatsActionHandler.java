package com.yunjivip.cloud.ws.gateway.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.Assert;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.AsrComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.MatsCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.MatsRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.MatsChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/19
 */
@Slf4j
@Component
public class MatsActionHandler implements ActionHandler {

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private AsrComponent asrComponent;

    @Autowired
    private MatsCache matsCache;

    @Autowired
    private MonitorCache monitorCache;

    @Override
    public void messageHandler(Session session, String message) {
        MatsRequest request = JSON.parseObject(message, MatsRequest.class);
        FlagEnum flag = FlagEnum.getFlag(request.getFlag());
        // 检查参数
        checkParams(flag, request);

        // 初始化asr请求
        if (FlagEnum.START.equals(flag)) {
            MatsChannelSelectorVO vo;
            //DCL 防止重复请求
            if (matsCache.hasSeq(request.getSeq())) {
                throw new BusinessException(ResponseStatus.LOCKED);
            }
            synchronized (request.getSeq()) {
                if (matsCache.hasSeq(request.getSeq())) {
                    throw new BusinessException(ResponseStatus.LOCKED);
                }
                String sid = SnowFlake.nextStrId();
                log.info("[MATS -> START] -> sid:{} -> 请求数据：{}", sid, request.toJSONString());
                // 第三方选举
                vo = channelSelectorService.matsChannelSelector(request.getFrom(), request.getTo(), request.getAuto(),
                        request.getFlow(), request.getDetectMode(), request.getAsrFormat(), request.getExtraParams(), request.getTtsFormat(), request.getSeq(), session);
                // 保存通道选择结果
                matsCache.put(sid, session, request, vo);
            }
            TransMonitorRecordVO recordVO = new TransMonitorRecordVO();
            recordVO.setTag(session.getTag());
            recordVO.setSeq(request.getSeq());
            recordVO.setAction(request.getAction());
            recordVO.setFromId(request.getFrom());
            recordVO.setToId(request.getTo());
            JSONObject channels = new JSONObject();
            channels.put("ASR", vo.getAsr().getTranslator().name());
            channels.put("TT", vo.getTt().getTranslator().name());
            channels.put("TTS", vo.getTts().getTranslator().name());
            recordVO.setChannels(channels.toJSONString());
            recordVO.setStatus(0);
            monitorCache.put(request.getSeq(), recordVO);
            // 向第三方发送start报文
            asrComponent.start(WsApiCodeEnum.MATS, request.getSid(), vo.getAsr());
        }

        // 发送asr结束请求
        if (FlagEnum.END.equals(flag)) {
            MatsRequest matsRequest = matsCache.getRequest(session.id().asLongText());
            if (null == matsRequest) {
                return;
            }
            log.info("[MATS -> END] -> sid:{} -> 请求数据：{}", matsRequest.getSid(), matsRequest.toJSONString());
            MatsChannelSelectorVO vo = matsCache.getChannelSelectVO(matsRequest.getSid());
            // 向第三方发送end报文
            if (null != vo) {
                asrComponent.end(WsApiCodeEnum.MATS, matsRequest.getSid(), vo.getAsr());
            }
        }
    }

    @Override
    public void binaryHandler(String sid, ByteBuf bytes) {
        // 如果已经start初始化好了之后,字节流数组上送给第三方
        asrComponent.doing(sid, bytes, matsCache.getChannelSelectVO(sid).getAsr());
        matsCache.refresh(sid);
    }

    /**
     * 参数校验
     *
     * @param flag    步骤
     * @param request 请求参数
     */
    private void checkParams(FlagEnum flag, MatsRequest request) {
        if (FlagEnum.START.equals(flag)) {
            AudioFormatEnum.getEnum(request.getAsrFormat());
            AudioFormatEnum.getEnum(request.getTtsFormat());
            Assert.check(StringUtils.isBlank(request.getMergerId()),ResponseStatus.BAD_REQUEST,"参数：mergerId, 不能为空");
            Assert.check(request.getTimestamp() == null || request.getTimestamp()==0, ResponseStatus.BAD_REQUEST, "参数：timestamp, 不能为空或者0");
            Assert.check(request.getFrom() == null || request.getFrom() == 0, ResponseStatus.BAD_REQUEST, "参数错误：from，不能为空或者0");
            Assert.check(request.getTo() == null || request.getTo() == 0, ResponseStatus.BAD_REQUEST, "参数错误：to，不能为空或者0");
            Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }
        if (FlagEnum.END.equals(flag)) {
            Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }
    }
}
