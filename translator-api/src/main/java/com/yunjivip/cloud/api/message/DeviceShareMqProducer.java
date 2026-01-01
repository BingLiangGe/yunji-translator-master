package com.yunjivip.cloud.api.message;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;


/**
 * DeviceShareMqProducer
 * <p>
 * Created by mike on 2025/05/16
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceShareMqProducer {

    private final ConnectionFactory connectionFactory;
    private RabbitTemplate rabbitTemplate;

    private static final String EXCHANGE_NAME = "device-share";
    private static final String ROUTE_KEY_BIND_OR_UNBIND = "bindOrUnbind";
    private static final String ROUTE_KEY_BIND_INFO = "bindInfo";

    @PostConstruct
    private void init() {
        // 声明 fanout 类型交换机
        FanoutExchange exchange = new FanoutExchange(EXCHANGE_NAME, true, true);
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.declareExchange(exchange);

        rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setExchange(EXCHANGE_NAME);
        rabbitTemplate.setMandatory(true);
    }

    public void sendBindOrUnbind(DeviceShareBindInfoDTO bindInfo, boolean bindOrUnbind) {
        JSONObject message = (JSONObject) JSON.toJSON(bindInfo);
        message.put("bind", bindOrUnbind); // 连接标志
        log.info("发送设备绑定/解绑消息 message: {}", message);
        rabbitTemplate.convertAndSend(ROUTE_KEY_BIND_OR_UNBIND, message.toString());
    }

    /**
     * 发送绑定信息消息
     */
    public void sendBindInfo(DeviceShareBindInfoDTO bindInfo, String sessionId, boolean connect) {
        JSONObject message = (JSONObject) JSON.toJSON(bindInfo);
        message.put("sessionId", sessionId);
        message.put("connect", connect); // 连接标志
        rabbitTemplate.convertAndSend(ROUTE_KEY_BIND_INFO, message.toString());
    }
}
