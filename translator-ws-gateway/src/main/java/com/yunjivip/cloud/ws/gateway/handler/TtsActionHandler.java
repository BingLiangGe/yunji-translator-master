package com.yunjivip.cloud.ws.gateway.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.Assert;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.TtsComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.cache.TtsCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.TtsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.TtsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.TtsChannelSelectorVO;
import io.netty.channel.ChannelId;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Tt消息处理类
 *
 * @author: X-TAN
 * @date: 2021-05-14 09:26
 */
@Slf4j
@Service
public class TtsActionHandler implements ActionHandler {

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private TtsCache ttsCache;

    @Autowired
    private TtsComponent ttsComponent;

    @Autowired
    private MonitorCache monitorCache;

    @Autowired
    private MonitorComponent monitorComponent;

    /**
     * @Author face
     * @Description tts语音合成处理服务
     * @Date 2021/11/8
     **/
    @Override
    public void messageHandler(Session session, String message) {
        TtsRequest request = JSON.parseObject(message, TtsRequest.class);
        String sid = SnowFlake.nextStrId();

        String seq = request.getSeq();
        if (ttsCache.hasSeq(request.getSeq())) {
            throw new BusinessException(ResponseStatus.LOCKED);
        }
        ChannelId channelId = session.id();
        String sessionId = channelId.asLongText();
        this.checkParams(request);
        TtsChannelSelectorVO vo = channelSelectorService.ttsChannelSelector(request.getTo(), request.getTtsFormat(), seq, session);
        log.info("语音识别选择器messageHandler，选择第三方服务通道,sessionId:{},sid:{},seq:{},data:{},{}", sessionId, sid, seq, JSON.toJSONString(vo),request.toJSONString());

        if (vo == null || vo.getTranslator() == null) {
            TtsResponse response = ttsCache.getResponse(sid);
            session.sendText(response.fail(ResponseStatus.TTS_NOT_FOUND).toJSONString());
            ttsCache.remove(sid);
            log.error("语音识别选择器messageHandler，路由第三方服务通道为空,sessionId:{},seq:{},{}", sessionId, seq, sid);
            TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
            if (record == null) {
                record = new TransMonitorRecordVO();
                record.setTag(session.getTag());
                record.setSeq(request.getSeq());
                record.setAction(request.getAction());
                record.setToId(request.getTo());
                JSONObject channels = new JSONObject();
                channels.put("TTS", vo.getTranslator().name());
                record.setChannels(channels.toJSONString());
            }
            record.setStatus(-1);
            record.setTtsResponse(response.fail(ResponseStatus.TTS_NOT_FOUND).toJSONString());
            record.setTtsConsumeTime(0L);
            record.setMessage(ResponseStatus.TTS_NOT_FOUND.reasonZh());
            monitorComponent.saveMonitorRecord(record);
            return;
        }

        //缓存服务通道的信息，初始化返回信息
        ttsCache.put(sid, session, request);

        TransMonitorRecordVO record = new TransMonitorRecordVO();
        record.setTag(session.getTag());
        record.setSeq(request.getSeq());
        record.setAction(request.getAction());
        record.setToId(request.getTo());
        record.setStatus(0);
        JSONObject channels = new JSONObject();
        channels.put("TTS", vo.getTranslator().name());
        record.setChannels(channels.toJSONString());
        monitorCache.put(request.getSeq(), record);
        //调用第三方
        ttsComponent.textToVoice(WsApiCodeEnum.TTS, vo, sid, request.getText(), request.getSound());
    }

    @Override
    public void binaryHandler(String sid, byte[] bytes) {
    }

    /**
     * 参数校验
     *
     * @param request
     */
    private void checkParams(TtsRequest request) {
        Assert.check(StringUtils.isBlank(request.getText()), ResponseStatus.BAD_REQUEST, "text不能为空");
        Assert.check(StringUtils.isBlank(request.getTtsFormat()), ResponseStatus.BAD_REQUEST, "ttsFormat不能为空");
        AudioFormatEnum.getEnum(request.getTtsFormat());
        Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "seq不能为空");
        Assert.check(request.getTo() == null || 0 == request.getTo(), ResponseStatus.BAD_REQUEST, "to不能为空或者0");
    }
}
