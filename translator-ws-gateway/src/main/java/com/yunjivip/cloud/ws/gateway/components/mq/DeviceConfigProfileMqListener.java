package com.yunjivip.cloud.ws.gateway.components.mq;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.constants.MqConstants;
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
 * 设备个性化配置 MQ 消费者
 * <p>
 * Created by mike on 2025/05/27
 */
@Slf4j
@Component
public class DeviceConfigProfileMqListener {

    @RabbitListener(bindings =
    @QueueBinding(value = @Queue, exchange = @Exchange(value = MqConstants.DEVICE_CONFIG_EXCHANGE,
            type = ExchangeTypes.FANOUT, autoDelete = Exchange.TRUE)))
    public void receiveMessage(@Payload String body) {
        if (StrUtil.isBlank(body)) return;

        JSONObject deviceConfig = JSON.parseObject(body);
        String tag = deviceConfig.getString("tag");
        if (StrUtil.isBlank(tag)) return;

        log.info("接收设备配置：tag: {}, config: {}", tag, deviceConfig);
        // 获取设备 Session，设置配置
        Map<String, Session> sessionMap = SessionCaches.getSessionMap(tag);
        if (MapUtil.isNotEmpty(sessionMap)) {
            sessionMap.values().forEach(session -> {
                log.info("设置设备配置到 Session。 tag: {}, session: {}", tag, session.id().asLongText());
                session.setAttribute(Session.DEVICE_CONFIG, deviceConfig);
            });
        }
    }
}
