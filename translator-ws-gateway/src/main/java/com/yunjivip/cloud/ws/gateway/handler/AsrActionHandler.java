package com.yunjivip.cloud.ws.gateway.handler;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.Assert;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.AsrComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.AsrCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.AsrRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelId;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ASR语音识别处理服务
 * @author: X-TAN
 * @date: 2021-05-10 19:59
 */
@Slf4j
@Service
public class AsrActionHandler implements ActionHandler {

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private AsrCache asrCache;

    @Autowired
    private AsrComponent asrComponent;



    @Autowired
    private MonitorComponent monitorComponent;

    /**
     * @Author face
     * @Description 缓存客户端唯一请求标识seq
     * @Date 2021/11/9
     **/
    private static Map<String, Boolean> seqInitMap = new ConcurrentHashMap<>();


    /**
     * @Author face
     * @Description ASR语音识别处理服务
     * @Date 2021/11/8
     **/
    @Override
    public void messageHandler(Session session, String message) {
        AsrRequest request = JSON.parseObject(message, AsrRequest.class);
        FlagEnum flag = FlagEnum.getFlag(request.getFlag());

        this.checkParams(flag, request);

        String seq = request.getSeq();
        ChannelId channelId = session.id();
        String sessionId = channelId.asLongText();
        log.info("ASR语音识别Handler,请求数据,seq:{},data:{}",seq,request.toJSONString());

        if (FlagEnum.START.equals(flag)) {
            if(asrCache.hasSeq(seq)) {
                throw new BusinessException(ResponseStatus.LOCKED);
            }
            synchronized (sessionId) {
                if (asrCache.hasSeq(seq)) {
                    throw new BusinessException(ResponseStatus.LOCKED);
                }
                String sid = SnowFlake.nextStrId();
                request.setSid(sid);
                AsrChannelSelectorVO vo = channelSelectorService.asrChannelSelector(seq, request.getFrom(), request.getTo(),
                        request.getAuto(), request.getFlow(), request.getDetectMode(), request.getAsrFormat(), request.getExtraParams(), session);
                log.info("ASR语音识别Handler,初始化选举结果,sid:{},seq:{},data:{}", sid, seq, JSON.toJSONString(vo));
                asrCache.put(sid, session, request, vo);
                asrComponent.start(WsApiCodeEnum.ASR, sid, vo);
                asrComponent.monirotAsr(seq, session, request, vo);
                seqInitMap.put(seq, true);
            }
        } else if (FlagEnum.END.equals(flag)) {
            AsrRequest asrRequest = asrCache.getRequest(sessionId);
            if(null == asrRequest) {
                monitorComponent.fail(seq, "ASR语音识别，END请求数据为空");
                log.error("ASR语音识别Handler，END请求数据为空,seq:{}", seq);
                return;
            }

            seq = asrRequest.getSeq();
            String sid = asrRequest.getSid();
            AsrChannelSelectorVO vo = asrCache.getChannelSelectVO(sid);
            log.info("ASR语音识别Handler，END选举结果,sid:{},seq:{},data:{}",sid,seq,JSON.toJSONString(vo));

            asrComponent.end(WsApiCodeEnum.ASR, sid, vo);
            seqInitMap.remove(seq);
        } else{
            monitorComponent.fail(seq, String.format("ASR语音识别处理服务，非法标识：%s", flag));
            log.error("ASR语音识别Handler，非法数据类型,seq:{}", seq);
        }
    }

    /**
     * @Author face
     * @Description ASR语音识别处理服务如果已经start初始化好了之后,字节流数组上送给第三方
     * @Date 2021/11/8
     **/
    @Override
    public void binaryHandler(String sid, ByteBuf bytes) {
        AsrChannelSelectorVO asrChannelSelectorVO = asrCache.getChannelSelectVO(sid);
        if(asrChannelSelectorVO == null){
            log.error("ASR语音识别处理服务binaryHandler,字节流数组上送给第三方过期:{}",sid);
            return;
        }
        asrComponent.doing(sid, bytes, asrChannelSelectorVO);
        asrCache.refresh(sid);
    }

    /**
     * 参数校验
     * @param flag       步骤
     * @param asrRequest 请求参数
     */
    private void checkParams(FlagEnum flag, AsrRequest asrRequest) {
        if (FlagEnum.START.equals(flag)) {
            AudioFormatEnum.getEnum(asrRequest.getAsrFormat());
            Assert.check(asrRequest.getFrom() == null || asrRequest.getFrom() == 0, ResponseStatus.BAD_REQUEST, "参数错误：from，不能为空或者0");
            Assert.check(StringUtils.isBlank(asrRequest.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }
        if (FlagEnum.END.equals(flag)) {
            Assert.check(StringUtils.isBlank(asrRequest.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }
    }
}
