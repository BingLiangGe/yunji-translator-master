package com.yunjivip.cloud.ws.gateway.components;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.config.RabbitMqProperty;
import com.yunjivip.cloud.ws.gateway.model.message.TranslatorUsageCollectionMessage;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Objects;

/**
 * mq消息推送
 *
 * @author: X-TAN
 * @date: 2024-01-04
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UsageCollectionRabbitMq {
    @NonNull
    private final RabbitMqProperty property;
    @NonNull
    private final RabbitAdmin rabbitAdmin;
    @NonNull
    private final ConnectionFactory connectionFactory;
    private RabbitTemplate rabbitTemplate;

    /**
     * 遍历声明交换机
     */
    @PostConstruct
    private void init() {
        // 声明用量采集交换机
        declareExchange(property.getUsageCollectionExchange());
        // 创建独有的 rabbitTemplate 实例
        rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMandatory(true);
        // 注册ack回调监听
        Callback callback = new Callback();
        rabbitTemplate.setConfirmCallback(callback);
        rabbitTemplate.setReturnCallback(callback);
        // more...
    }

    /**
     * 创建Topic交换机
     *
     * @param exchangeName
     */
    private void declareExchange(String exchangeName) {
//        TopicExchange exchange = new TopicExchange(exchangeName);
        DirectExchange exchange = new DirectExchange(exchangeName);
        rabbitAdmin.declareExchange(exchange);
    }

    /**
     * 推送VT使用的秒数消息
     */
    public void vtUsageDurationPush(String vtBusinessType, Session session, String businessId, Integer from, Integer to, String channel, Long time) {
        if (StringUtils.isBlank(vtBusinessType)) {
            return;
        }
        if (Objects.isNull(time)) {
            return;
        }
        TranslatorUsageCollectionMessage translatorUsageCollectionMessage = vtUsageDurationPushMessageBuild(vtBusinessType, session, businessId, from, to, channel, time);
        sendUsageCollectionMessage(translatorUsageCollectionMessage);
        log.info("UsageCollection-{} -> VT -> {}", vtBusinessType, JSON.toJSONString(translatorUsageCollectionMessage));
    }

    /**
     * 往交换机中投递翻译用量消息
     *
     * @param message
     */
    public void sendUsageCollectionMessage(TranslatorUsageCollectionMessage message) {
        rabbitTemplate.convertAndSend(property.getUsageCollectionExchange(), property.getUsageCollectionRouteKey(), JSON.toJSONString(message));
    }

    /**
     * 推送ASR使用的秒数消息
     *
     * @param sid
     */
    public void asrUsageDurationPush(WsApiCodeEnum apiCode, Session session, String sid, Integer from, String channel, Long asrTime) {
        if (Objects.isNull(asrTime)) {
            return;
        }
        TranslatorUsageCollectionMessage translatorUsageCollectionMessage = asrUsageDurationPushMessageBuild(apiCode, session, sid, from, channel, asrTime);
        sendUsageCollectionMessage(translatorUsageCollectionMessage);
        log.info("UsageCollection-{} -> ASR -> {}", apiCode, JSON.toJSONString(translatorUsageCollectionMessage));
    }

    /**
     * 推送 TT 翻译的字数，包含标点符号
     *
     * @param sid
     * @param ttLength 字数
     */
    public void ttLengthPush(WsApiCodeEnum apiCode, Session session, String sid, Integer from, Integer to, String channel, Long ttLength) {
        if (Objects.isNull(ttLength)) {
            return;
        }
        TranslatorUsageCollectionMessage translatorUsageCollectionMessage = ttLengthPushMessageBuild(apiCode, session, sid, from, to, channel, ttLength);
        sendUsageCollectionMessage(translatorUsageCollectionMessage);
        log.info("UsageCollection-{} -> TT -> {}", apiCode, JSON.toJSONString(translatorUsageCollectionMessage));
    }

    /**
     * 推送 TTS 翻译的字数，包含标点符号
     *
     * @param sid
     * @param ttsLength 字数
     */
    public void ttsLengthPush(WsApiCodeEnum apiCode, Session session, String sid, Integer to, String channel, Long ttsLength) {
        if (Objects.isNull(ttsLength)) {
            return;
        }
        TranslatorUsageCollectionMessage translatorUsageCollectionMessage = ttsLengthPushMessageBuild(apiCode, session, sid, to, channel, ttsLength);
        sendUsageCollectionMessage(translatorUsageCollectionMessage);
        log.info("UsageCollection-{} -> TTS -> {}", apiCode, JSON.toJSONString(translatorUsageCollectionMessage));
    }

    private TranslatorUsageCollectionMessage vtUsageDurationPushMessageBuild(String vtBusinessType,
                                                                             Session session,
                                                                             String businessId, Integer from, Integer to, String channel, Long time) {
        TranslatorUsageCollectionMessage translatorUsageCollectionMessage = new TranslatorUsageCollectionMessage();
        translatorUsageCollectionMessage.setSid(businessId);
        translatorUsageCollectionMessage.setFrom(from);
        translatorUsageCollectionMessage.setTo(to);
        translatorUsageCollectionMessage.setChannel(channel);
        translatorUsageCollectionMessage.setBusinessType(StrUtil.blankToDefault(session.getBusinessType(), vtBusinessType));
        translatorUsageCollectionMessage.setDeviceTag(session.getTag());
        translatorUsageCollectionMessage.setType(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.VT.name());
        translatorUsageCollectionMessage.setValue(time);
        return translatorUsageCollectionMessage;
    }

    private TranslatorUsageCollectionMessage asrUsageDurationPushMessageBuild(WsApiCodeEnum apiCode, Session session, String sid, Integer from, String channel, Long asrTime) {
        TranslatorUsageCollectionMessage translatorUsageCollectionMessage = new TranslatorUsageCollectionMessage();
        translatorUsageCollectionMessage.setSid(sid);
        translatorUsageCollectionMessage.setFrom(from);
        translatorUsageCollectionMessage.setChannel(channel);
        translatorUsageCollectionMessage.setBusinessType(StrUtil.blankToDefault(session.getBusinessType(), apiCode.name()));
        translatorUsageCollectionMessage.setDeviceTag(session.getTag());
        translatorUsageCollectionMessage.setType(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.ASR.name());
        translatorUsageCollectionMessage.setValue(asrTime);
        return translatorUsageCollectionMessage;
    }

    private TranslatorUsageCollectionMessage ttLengthPushMessageBuild(WsApiCodeEnum apiCode, Session session, String sid, Integer from, Integer to, String channel, Long ttLength) {
        TranslatorUsageCollectionMessage translatorUsageCollectionMessage = new TranslatorUsageCollectionMessage();
        translatorUsageCollectionMessage.setSid(sid);
        translatorUsageCollectionMessage.setBusinessType(StrUtil.blankToDefault(session.getBusinessType(), apiCode.name()));
        translatorUsageCollectionMessage.setAppId(session.getAppId());
        translatorUsageCollectionMessage.setFrom(from);
        translatorUsageCollectionMessage.setTo(to);
        translatorUsageCollectionMessage.setChannel(channel);
        translatorUsageCollectionMessage.setDeviceTag(session.getTag());
        translatorUsageCollectionMessage.setType(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.TT.name());
        translatorUsageCollectionMessage.setValue(ttLength);
        return translatorUsageCollectionMessage;
    }

    private TranslatorUsageCollectionMessage ttsLengthPushMessageBuild(WsApiCodeEnum apiCode, Session session, String sid, Integer to, String channel, Long ttsLength) {
        TranslatorUsageCollectionMessage translatorUsageCollectionMessage = new TranslatorUsageCollectionMessage();
        translatorUsageCollectionMessage.setSid(sid);
        translatorUsageCollectionMessage.setTo(to);
        translatorUsageCollectionMessage.setAppId(session.getAppId());
        translatorUsageCollectionMessage.setDeviceTag(session.getTag());
        translatorUsageCollectionMessage.setBusinessType(StrUtil.blankToDefault(session.getBusinessType(), apiCode.name()));
        translatorUsageCollectionMessage.setChannel(channel);
        translatorUsageCollectionMessage.setType(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.TTS.name());
        translatorUsageCollectionMessage.setValue(ttsLength);
        return translatorUsageCollectionMessage;
    }


    /**
     * 消息回调与确认
     *
     * @author: X-TAN
     * @date: 2024-01-04
     */
    private static class Callback implements RabbitTemplate.ReturnCallback, RabbitTemplate.ConfirmCallback {
        /**
         * 消息是否成功投递到交换机中
         *
         * @param correlationData 数据
         * @param ack             是否投递成功
         * @param cause           nack的原因
         */
        @Override
        public void confirm(CorrelationData correlationData, boolean ack, String cause) {
            if (!ack) {
                log.info("翻译用量消息 -> 消息发送到 exchange 失败,原因: {}", cause);
            }
        }

        /**
         * 收到的推送的客户端回调消息
         *
         * @param message    回调消息
         * @param replyCode  应答码
         * @param replyText  原因
         * @param exchange   交换机
         * @param routingKey 路由key
         */
        @Override
        public void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey) {
            log.info("翻译用量消息：{} 应答码：{} 原因：{} 交换机: {}  路由键: {}", JSON.toJSONString(message.getBody()), replyCode, replyText, exchange, routingKey);
        }
    }

}
