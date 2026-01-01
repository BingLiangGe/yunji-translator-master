package com.yunjivip.cloud.ws.gateway.consumer.business;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.cache.TtsCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.components.record.TtsRecordComponent;
import com.yunjivip.cloud.ws.gateway.handler.TtsActionHandler;
import com.yunjivip.cloud.ws.gateway.model.message.TranslatorUsageCollectionMessage;
import com.yunjivip.cloud.ws.gateway.model.request.TtsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.TtsResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Tts消费者
 *
 * @author: X-TAN
 * @date: 2021-05-19 14:51
 */
@Slf4j
@Service
public class TtsBusinessConsumer implements BusinessConsumer {

    @Autowired
    private TtsCache ttsCache;
    @Autowired
    private TtsRecordComponent ttsRecordComponent;

    @Autowired
    private TtsActionHandler ttsActionHandler;

    @Autowired
    private MonitorComponent monitorComponent;

    @Autowired
    private MonitorCache monitorCache;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    /**
     * @Author yang
     * @Description TTS业务消费者
     * @Date 2022/11/13  10:25 PM
     **/
    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            log.info("TTS业务消费者接受消息:{} ", JSON.toJSONString(messageInfo));
            String sid = messageInfo.getSid();
            Session session = ttsCache.getSession(sid);
            if (ObjectUtil.isEmpty(session)) {
                log.error("TTS业务消费者,未找到对应的客户端推送管道:{},{}", sid, JSON.toJSONString(messageInfo));
                return;
            }
            TtsResponse response = ttsCache.getResponse(sid);
            TtsRequest request = ttsCache.getRequest(sid);
            if (messageInfo.isSuccess()) {
                TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
                // 推送TTS扣费
                JSONObject jsonObject = JSON.parseObject(record.getChannels());
                usageCollectionRabbitMq.ttsLengthPush(
                        WsApiCodeEnum.TTS, session, request.getSid(), request.getTo(),
                        jsonObject.getString(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.TTS.name()),
                        Optional.ofNullable(request.getText()).filter(StringUtils::isNotBlank).map(it -> (long) it.length()).orElse(null)
                );
                session.sendText(response.success(messageInfo.getData()).toJSONString());
                //移除该请求所有的缓存
                ttsRecordComponent.saveRecordAndRemoveCache(session, messageInfo.getChannelCode(), response, messageInfo.getTime(), messageInfo.isNewDictionary());
                record.setStatus(1);
                record.setTtsResponse(messageInfo.getData());
                record.setTtsConsumeTime(messageInfo.getTime());
                monitorComponent.saveMonitorRecord(record);
            } else {
                log.error("TTS业务消费者,翻译失败重新容错处理，当前翻译sid:{},语言id：{}, 翻译通道：{}", sid, response.getTo(), messageInfo.getChannelCode());
//                ttsActionHandler.messageHandler(session, ttsCache.getRequest(messageInfo.getSid()).toJSONString());
            }
        } catch (Exception e) {
            log.error("TTS业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        } finally {
            //移除该请求所有缓存
            ttsCache.remove(messageInfo.getSid());
        }
    }
}
