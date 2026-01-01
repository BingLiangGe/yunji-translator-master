package com.yunjivip.cloud.ws.gateway.consumer.business;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.AsrCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.components.record.AsrRecordComponent;
import com.yunjivip.cloud.ws.gateway.model.message.TranslatorUsageCollectionMessage;
import com.yunjivip.cloud.ws.gateway.model.request.AsrRequest;
import com.yunjivip.cloud.ws.gateway.model.response.AsrResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Asr消费者
 * @author: X-TAN
 * @date: 2021-05-11 11:01
 */
@Slf4j
@Component
public class AsrBusinessConsumer implements BusinessConsumer {

    @Autowired
    private AsrCache asrCache;

    @Autowired
    private MonitorCache monitorCache;

    @Autowired
    private AsrRecordComponent asrRecordComponent;

    @Autowired
    private MonitorComponent monitorComponent;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            String sid = messageInfo.getSid();
            Session session = asrCache.getSession(sid);
            if (null == session) {
                log.error("[asr-consumer]未找到对应的客户端推送管道, sid:{},消息：{} ", sid, JSON.toJSONString(messageInfo));
                return;
            }
            String sessionId = session.id().asLongText();
            AsrRequest request = asrCache.getRequest(sessionId);
            AsrResponse asrResponse = asrCache.getResponse(sid);
            TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
            if (!messageInfo.isSuccess()) {
                log.error("ASR业务消费者,翻译失败重新容错处理，当前翻译sid:{} 翻译通道：{},asrResponse:{}", sid, messageInfo.getChannelCode(), asrResponse);
                session.sendText(asrResponse.fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
                //保存识别记录并且移除缓存
                asrRecordComponent.saveRecordAndRemoveCache(session, messageInfo.getChannelCode(), asrResponse, messageInfo.getTime());
                record.setMessage(messageInfo.getMsg());
                record.setStatus(-1);
                record.setAsrResponse(asrResponse.fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
                record.setAsrConsumeTime(messageInfo.getTime());
                monitorComponent.saveMonitorRecord(record);
                if (messageInfo.isDisConnected()) {
                    asrCache.remove(messageInfo.getSid());
                }
                return;
            }

            //如果没有开启流式返回，并且返回的数据不是最终结果，则丢弃
            if (!Objects.equals(request.getFlow(), 1)) {
                //如果是最后一句话，释放缓存
                if (messageInfo.isLast()) {
                    // 推送 asr 使用时长
                    Long asrUsageDuration = asrCache.getAsrUsageDuration(messageInfo.getSid());
                    JSONObject jsonObject = JSON.parseObject(record.getChannels());
                    usageCollectionRabbitMq.asrUsageDurationPush(WsApiCodeEnum.ASR, session, messageInfo.getSid(), request.getFrom(),
                            jsonObject.getString(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.ASR.name()), asrUsageDuration);
                    session.sendText(asrResponse.success(messageInfo.getData(), messageInfo.isLast(), messageInfo.getLangId()).toJSONString());
                    //保存识别记录并且移除缓存
                    asrRecordComponent.saveRecordAndRemoveCache(session, messageInfo.getChannelCode(), asrResponse, messageInfo.getTime());
                    record.setStatus(1);
                    record.setAsrResponse(asrResponse.success(messageInfo.getData(), messageInfo.isLast(), messageInfo.getLangId()).toJSONString());
                    record.setAsrConsumeTime(messageInfo.getTime());
                    monitorComponent.saveMonitorRecord(record);
                }
                return;
            }
            //如果开启了流式返回任何成功结果
            session.sendText(asrResponse.success(messageInfo.getData(), messageInfo.isLast(), messageInfo.getLangId()).toJSONString());

            //如果是最后一句话，保存识别记录并且移除缓存
            if (asrResponse.getIsLast()) {
                // 推送 asr 使用时长
                Long asrUsageDuration = asrCache.getAsrUsageDuration(messageInfo.getSid());
                JSONObject jsonObject = JSON.parseObject(record.getChannels());
                usageCollectionRabbitMq.asrUsageDurationPush(WsApiCodeEnum.ASR, session, messageInfo.getSid(), request.getFrom(), jsonObject.getString(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.ASR.name()), asrUsageDuration);
                asrRecordComponent.saveRecordAndRemoveCache(session, messageInfo.getChannelCode(), asrResponse, messageInfo.getTime());
                record.setStatus(1);
                record.setAsrResponse(asrResponse.success(messageInfo.getData(), messageInfo.isLast(), messageInfo.getLangId()).toJSONString());
                record.setAsrConsumeTime(messageInfo.getTime());
                monitorComponent.saveMonitorRecord(record);
            }
        } catch (Exception e) {
            log.error("ASR业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        }
    }
}
