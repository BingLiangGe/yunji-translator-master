package com.yunjivip.cloud.ws.gateway.components.mq;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCaches;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 设备共享 Mq消息监听
 * <p>
 * Created by mike on 2025/05/16
 */
@Slf4j
@Component
public class DeviceShareMqListener {

    private static final String EXCHANGE_NAME = "device-share";
    private static final String SATS_EVENT_EXCHANGE = "sats-event"; // sats事件exchange
    private static final String CTRL_EVENT_EXCHANGE = "ctrl-event"; // ctrl事件exchange
    private static final String ROUTE_KEY_BIND_OR_UNBIND = "bindOrUnbind";
    private static final String ROUTE_KEY_BIND_INFO = "bindInfo";

    @RabbitListener(bindings =
    @QueueBinding(value = @Queue, exchange =
    @Exchange(value = EXCHANGE_NAME, type = ExchangeTypes.FANOUT, autoDelete = Exchange.TRUE),
            key = {ROUTE_KEY_BIND_OR_UNBIND, ROUTE_KEY_BIND_INFO}))
    public void receiveMessage(@Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routeingKey, @Payload String body) {
        if (StrUtil.isBlank(body)) return;
        JSONObject message = JSON.parseObject(body);
        try {
            log.info("设备共享接收消息 routeingKey: {}, message: {}", routeingKey, message);
            // 绑定/解绑消息
            if (ROUTE_KEY_BIND_OR_UNBIND.equals(routeingKey)) {
                handleBindOrUnbind(message);
            }
            // 绑定信息消息
            if (ROUTE_KEY_BIND_INFO.equals(routeingKey)) {
                handleBindInfo(message);
            }
        } catch (Exception e) {
            log.error("设备共享消息消费异常 routeingKey: {}, message: {}", routeingKey, message, e);
        }
    }

    /**
     * 监听 SATS, CTRL 响应mq消息，推送给共享设备
     */
    @RabbitListener(bindings = {
            @QueueBinding(value = @Queue, exchange = @Exchange(value = SATS_EVENT_EXCHANGE, type = ExchangeTypes.FANOUT, autoDelete = Exchange.TRUE)),
            @QueueBinding(value = @Queue, exchange = @Exchange(value = CTRL_EVENT_EXCHANGE, type = ExchangeTypes.FANOUT, autoDelete = Exchange.TRUE))
    })
    public void onSatsOrCtrlResponseMessage(@Payload String body) {
        JSONObject message = JSON.parseObject(body);
        DeviceShareBindInfoDTO bindInfo = message.getObject(Session.DEVICE_BIND_INFOS, DeviceShareBindInfoDTO.class);
        message.remove(Session.DEVICE_BIND_INFOS);
        if (bindInfo != null) {
            bindInfo.getPushDeviceTags().forEach(tag -> {
                SessionCaches.getSessionMap(tag).forEach((sessionId, session) -> {
                    session.sendText(message.toJSONString());
                });
            });
        }
    }

    private void handleBindOrUnbind(JSONObject message) {
        boolean bind = message.getBooleanValue("bind");
        // 处理绑定信息
        handleBindInfo(message.fluentPut("connect", bind));
        // 推送绑定/解绑消息给从设备
        DeviceShareBindInfoDTO bindInfo = message.toJavaObject(DeviceShareBindInfoDTO.class);
        if (bind) {
            BindOrUnbindResponse response = new BindOrUnbindResponse(
                    MessageType.bind_notify,
                    bindInfo.getMasterDeviceTag(),
                    null,
                    bindInfo.getDeviceTag()
            );
            SessionCaches.getSessionMap(bindInfo.getMasterDeviceTag())
                    .forEach((sessionId, session) -> {
                        session.sendText(response.toString());
                        log.info("》》》发送设备绑定消息, tag: {}, data: {}, sessionId: {}",
                                session.getTag(), response, sessionId);
                    });
        } else {
            bindInfo.getBindDevices().forEach(bindInfoDTO -> {
                BindOrUnbindResponse response = new BindOrUnbindResponse(
                        MessageType.unbind_notify,
                        bindInfoDTO.getDeviceTag(),
                        bindInfoDTO.getMasterDeviceTag(),
                        null
                );
                SessionCaches.getSessionMap(bindInfoDTO.getDeviceTag())
                        .forEach((sessionId, session) -> {
                            session.sendText(response.toString());
                            log.info("《《《 发送设备解绑消息, tag: {}, data: {}, sessionId: {}",
                                    session.getTag(), response, sessionId);
                        });
            });
        }
    }

    private void handleBindInfo(JSONObject message) {
        // 设备在线连接标志
        DeviceShareBindInfoDTO bindInfo = message.toJavaObject(DeviceShareBindInfoDTO.class);
        // ws sessionId
        String sessionId = message.getString("sessionId");
        // 获取连接状态
        boolean connect = message.getBooleanValue("connect");
        // 获取所有绑定关系
        Map<String, DeviceShareBindInfoDTO> allBindDevices = bindInfo.getMergedBindDevices();
        allBindDevices.forEach((tag, _bindInfo) -> {
            SessionCaches.getSessionMap(tag).forEach((_sessionId, _session) -> {
                if (connect) {
                    // 设置绑定信息到 Session
                    _session.setAttribute(Session.DEVICE_BIND_INFOS, _bindInfo);
                    log.info("》》》设置设备共享绑定信息 tag: {}, sessionId: {}, bindInfo: {}",
                            _session.getTag(), _sessionId, JSON.toJSONString(_bindInfo));
                } else {
                    if (message.containsKey("bind")) { // 解绑
                        // 移除绑定信息
                        DeviceShareBindInfoDTO bindInfoDTO = _session.removeAttribute(Session.DEVICE_BIND_INFOS);
                        log.info("《《《 移除设备共享绑定信息 tag: {}, sessionId: {}, bindInfo: {}",
                                _session.getTag(), _sessionId, JSON.toJSONString(bindInfoDTO));
                    }
                }
            });
        });
    }

    private enum MessageType {
        bind_notify, // 绑定通知
        unbind_notify, // 解绑通知
    }

    @Getter
    @AllArgsConstructor
    private static class BindOrUnbindResponse {
        private MessageType type; // 消息类型
        private String deviceTag; // 当前设备
        private String masterDeviceTag; // 主设备
        private String bindDeviceTag; // 绑定设备

        @Override
        public String toString() {
            return JSON.toJSONString(this);
        }
    }
}
