package com.yunjivip.cloud.ws.gateway.components.mq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * AbstractRabbitMq 抽象mq
 * <p>
 * Created by mike on 2024/11/19
 */
public abstract class AbstractRabbitMq implements InitializingBean,
        RabbitTemplate.ReturnCallback, RabbitTemplate.ConfirmCallback {

    @Autowired
    private RabbitAdmin rabbitAdmin;
    @Autowired
    private ConnectionFactory connectionFactory;
    protected final Exchange exchange;
    protected RabbitTemplate rabbitTemplate;

    /**
     * {@link org.springframework.amqp.core.ExchangeTypes}
     */
    public AbstractRabbitMq(String exchangeType, String exchangeName) {
        this.exchange = new CustomExchange(exchangeName, exchangeType,
                true, true);
    }

    @Override
    public void afterPropertiesSet() {
        rabbitAdmin.declareExchange(exchange);
        rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMandatory(true);
        // 注册ack回调监听
        rabbitTemplate.setConfirmCallback(this);
        rabbitTemplate.setReturnCallback(this);
    }

    /**
     * 发送消息
     *
     * @param message 消息数据
     */
    protected void sendMessage(Object message) {
        sendMessage(exchange.getName(), message);
    }

    /**
     * 发送消息
     *
     * @param routingKey 路由键
     * @param message 消息数据
     */
    protected void sendMessage(String routingKey, Object message) {
        rabbitTemplate.convertAndSend(exchange.getName(), routingKey, JSON.toJSONString(message));
    }

    /**
     * 发送消息
     *
     * @param json       消息数据
     * @param expiration 消息过期时间
     */
    protected void sendMessage(String json, Duration expiration) {
        sendMessage(exchange.getName(), json, expiration);
    }

    /**
     * 发送消息
     *
     * @param routingKey 路由键
     * @param json       消息数据
     * @param expiration 消息过期时间
     */
    protected void sendMessage(String routingKey, String json, Duration expiration) {
        Message msg = MessageBuilder.withBody(json.getBytes(StandardCharsets.UTF_8))
                .setExpiration(String.valueOf(expiration.getSeconds() * 1000))
                .build();
        rabbitTemplate.convertAndSend(exchange.getName(), routingKey, msg);
    }

    /**
     * 发送消息
     *
     * @param message    消息数据
     * @param expiration 消息过期时间
     */
    protected void sendMessage(JSONObject message, Duration expiration) {
        sendMessage(exchange.getName(), message.toJSONString(), expiration);
    }

    /**
     * 发送消息
     *
     * @param routingKey 路由键
     * @param message    消息数据
     * @param expiration 消息过期时间
     */
    protected void sendMessage(String routingKey, JSONObject message, Duration expiration) {
        sendMessage(routingKey, message.toJSONString(), expiration);
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {

    }

    @Override
    @SuppressWarnings("all")
    public void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey) {

    }
}
