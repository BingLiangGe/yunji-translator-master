package com.yunjivip.cloud.api.message;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.api.message.model.TranslatorUsageCollectionMessage;
import com.yunjivip.cloud.api.property.RabbitMqProperty;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * ApiUsageCollectionMq api使用情况收集mq
 * <p>
 * Created by mike on 2025/01/05
 */
@Component
@RequiredArgsConstructor
public class ApiUsageCollectionMq {

    private final RabbitMqProperty property;
    private final ConnectionFactory connectionFactory;
    private RabbitTemplate rabbitTemplate;

    /**
     * 遍历声明交换机
     */
    @PostConstruct
    private void init() {
        // 声明用量采集交换机
        DirectExchange exchange = new DirectExchange(property.getUsageCollectionExchange());
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.declareExchange(exchange);
        // 创建独有的 rabbitTemplate 实例
        rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMandatory(true);
    }

    @Async
    public void send(TranslatorUsageCollectionMessage message) {
        if (message != null) {
            rabbitTemplate.convertAndSend(property.getUsageCollectionExchange(),
                    property.getUsageCollectionRouteKey(), JSON.toJSONString(message));
        }
    }
}
