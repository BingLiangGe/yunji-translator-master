package com.yunjivip.cloud.ws.gateway.consumer.business;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.basic.ct.CtMessage;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.CtCache;
import com.yunjivip.cloud.ws.gateway.model.request.CtRequest;
import com.yunjivip.cloud.ws.gateway.model.response.CtResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.CtChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Ct 消费者
 * <p>
 * Created by mike on 2025/04/25
 *
 * @see BusinessConsumer
 */
@Slf4j
@Component
public class CtBusinessConsumer implements BusinessConsumer {

    @Autowired
    private CtCache ctCache;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            Session session = ctCache.getSession(messageInfo.getSid());
            if (null == session) {
                log.error("[ct-consumer]未找到对应的客户端推送管道, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            CtResponse response = ctCache.getResponse(messageInfo.getSid());
            CtRequest request = ctCache.getRequest(session.id().asLongText());
            if (request == null || response == null) {
                log.error("[ct-consumer]请求或响应数据已失效, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            ctResponse(session, messageInfo, request, response);
        } catch (Exception e) {
            log.error("CT业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        }
    }

    /**
     * ct消息处理
     */
    private void ctResponse(Session session, MessageInfo messageInfo, CtRequest request, CtResponse response) {
        CtChannelSelectorVO vo = ctCache.getChannelSelectVO(messageInfo.getSid());
        CtMessage ctMessage = (CtMessage) messageInfo.getObjectData();
        if (!messageInfo.isSuccess()) {
            log.error("ct消息失败响应,messageInfo:{},atsRequest:{},atsResponse:{}", JSON.toJSONString(messageInfo), JSON.toJSONString(request), response);
            ResponseStatus responseStatus = ObjectUtil.defaultIfNull(messageInfo.getResponseStatus(), ResponseStatus.ASR_NOT_FOUND);
            session.sendText(response.fail(responseStatus).toString());
            if (messageInfo.isDisConnected()) {
                ctCache.remove(messageInfo.getSid());
            }
            return;
        }
        CtResponse ctResponse = response.toResponse(messageInfo);
        session.sendText(ctResponse.toString());
        //如果是最后一句话，释放缓存
        if (messageInfo.isLast() && messageInfo.getNoMatch() != Boolean.TRUE) {
            // 推送 ct 使用时长
            usageCollectionRabbitMq.asrUsageDurationPush(WsApiCodeEnum.CT, session, messageInfo.getSid(),
                    ctMessage.getLangId(), vo.getTranslator().name(), messageInfo.getTime());
        }
    }
}
