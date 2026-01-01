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
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.cache.TtCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.components.record.TtRecordComponent;
import com.yunjivip.cloud.ws.gateway.model.message.TranslatorUsageCollectionMessage;
import com.yunjivip.cloud.ws.gateway.model.request.TtRequest;
import com.yunjivip.cloud.ws.gateway.model.response.TtResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Tt消费者
 *
 * @author: X-TAN
 * @date: 2021-05-14 14:26
 */
@Slf4j
@Service
public class TtBusinessConsumer implements BusinessConsumer {

    @Autowired
    private TtCache ttCache;
    @Autowired
    private TtRecordComponent ttRecordComponent;

    @Autowired
    private MonitorCache monitorCache;

    @Autowired
    private MonitorComponent monitorComponent;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    /**
     * @Author yang
     * @Description TT业务消费者
     * @Date 2022/11/13  10:25 PM
     **/
    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            log.info("TT业务消费者接受消息：{} ", JSON.toJSONString(messageInfo));
            String sid = messageInfo.getSid();
            Session session = ttCache.getSession(sid);
            if (null == session) {
                log.error("TT业务消费者,未找到对应的客户端推送管道,sid:{},info:{} ", sid, JSON.toJSONString(messageInfo));
                return;
            }
            TtResponse ttResponse = ttCache.getResponse(messageInfo.getSid());
            TtRequest request = ttCache.getRequest(messageInfo.getSid());
            TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
            if (messageInfo.isSuccess()) {
                // 推送TT扣费
                JSONObject jsonObject = JSON.parseObject(record.getChannels());
                usageCollectionRabbitMq.ttLengthPush(WsApiCodeEnum.TT, session, request.getSid(), request.getFrom(), request.getTo(),
                        jsonObject.getString(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.TT.name()),
                        Optional.ofNullable(messageInfo.getData()).filter(StringUtils::isNotBlank).map(it -> (long) it.length()).orElse(null)
                );
                session.sendText(ttResponse.success(messageInfo.getData()).toJSONString());
                record.setStatus(1);
                record.setTtResponse(ttResponse.success(messageInfo.getData()).toJSONString());
                record.setTtConsumeTime(messageInfo.getTime());
                monitorComponent.saveMonitorRecord(record);
            } else {
                log.error("TT业务消费者,翻译失败，当前翻译sid:{},语言id：{}, 翻译通道：{},ttResponse:{}", sid, ttResponse.getTo(), messageInfo.getChannelCode(), ttResponse);
                session.sendText(ttResponse.fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
                record.setStatus(-1);
                record.setTtResponse(ttResponse.fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
                record.setMessage(ResponseStatus.TT_NOT_FOUND.reasonZh());
                monitorComponent.saveMonitorRecord(record);
            }
            //移除该请求所有的缓存
            ttRecordComponent.saveRecordAndRemoveCache(session, messageInfo.getChannelCode(), ttResponse, messageInfo.getTime(), messageInfo.isNewDictionary());
        } catch (Exception e) {
            log.error("TT业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        } finally {
            ttCache.remove(messageInfo.getSid());
        }
    }
}
