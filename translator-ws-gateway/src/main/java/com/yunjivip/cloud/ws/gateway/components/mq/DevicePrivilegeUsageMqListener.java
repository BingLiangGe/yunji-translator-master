package com.yunjivip.cloud.ws.gateway.components.mq;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCaches;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * DevicePrivilegeUsageMqListener 设备功能是否可用消息监听
 * <p>
 * Created by mike on 2025/02/24
 */
@Slf4j
@Component
public class DevicePrivilegeUsageMqListener {

    private static final String NAME = "device-privilege-usage";

    @RabbitListener(bindings =
    @QueueBinding(value = @Queue, exchange = @Exchange(value = NAME, type = ExchangeTypes.FANOUT, autoDelete = Exchange.TRUE)))
    public void receiveMessage(@Payload String body) {
        if (StrUtil.isBlank(body)) {
            return;
        }
        JSONObject message = JSON.parseObject(body);
        log.info("{} 接收设备功能是否可用消息======= {}", NAME, JSON.toJSONString(message));
        handleMessage(message);
    }

    private void handleMessage(JSONObject message) {
        String tag = message.getString("tag");
        JSONObject businessTypeUsages = message.getJSONObject(Session.BUSINESS_TYPE_USAGES);
        Map<String, Session> sessionMap = SessionCaches.getSessionMap(tag);
        if (MapUtil.isNotEmpty(sessionMap)) {
            sessionMap.values().forEach(session -> {
                // 设置业务功能可用状态到session
                session.setAttribute(Session.BUSINESS_TYPE_USAGES, businessTypeUsages);
                log.info("==> 设置可用业务功能到session. sid: {}, tag: {}, businessTypeUsages: {}",
                        session.id().asLongText(), tag, businessTypeUsages);
            });
        }
    }
}
