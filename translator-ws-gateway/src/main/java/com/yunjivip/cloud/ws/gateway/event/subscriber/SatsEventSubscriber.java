package com.yunjivip.cloud.ws.gateway.event.subscriber;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.event.EventBean;
import com.yunjivip.cloud.core.event.EventSubscriber;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.mq.AbstractRabbitMq;
import com.yunjivip.cloud.ws.gateway.config.EventSubscribeProperty;
import com.yunjivip.cloud.ws.gateway.event.model.SatsResponseEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * SatsEventSubscriber SATS事件订阅
 * <p>
 * Created by mike on 2025/04/20
 */
@Slf4j
@Component
public class SatsEventSubscriber extends AbstractRabbitMq {

    private static final String EVENT_EXCHANGE = "sats-event"; // sats事件exchange
    private static final String EVENT_RESPONSE_KEY = "response"; // 响应数据
    @Autowired
    private EventSubscribeProperty subscribeProperty;

    public SatsEventSubscriber() {
        super(ExchangeTypes.FANOUT, EVENT_EXCHANGE);
    }

    @EventBean(SatsResponseEvent.class)
    EventSubscriber<SatsResponseEvent> satsResponse() {
        return event -> {
            if (subscribeProperty.containsBusinessType(WsApiCodeEnum.SATS, event.getRequest().getBusinessType())) {
                Session session = event.getSession();
                DeviceShareBindInfoDTO bindInfo = session.getAttribute(Session.DEVICE_BIND_INFOS);
                if (bindInfo == null || !bindInfo.hasBindDevices()) {
                    return;
                }
                JSONObject message = (JSONObject) JSON.toJSON(event.getResponse());
                message.put(Session.DEVICE_BIND_INFOS, bindInfo);
                // 推送SATS响应mq消息
                sendMessage(EVENT_RESPONSE_KEY, message, Duration.ofMinutes(1));
            }
        };
    }
}
