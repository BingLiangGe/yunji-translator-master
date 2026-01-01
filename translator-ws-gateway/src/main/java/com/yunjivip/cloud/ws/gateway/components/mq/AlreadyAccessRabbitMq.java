package com.yunjivip.cloud.ws.gateway.components.mq;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsUseSceneEnum;
import com.yunjivip.cloud.core.model.Response;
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

import java.time.Duration;
import java.util.Map;

/**
 * ws已在线mq消息
 * <p>
 * Created by mike on 2025/04/22
 *
 * @see AbstractRabbitMq
 */
@Slf4j
@Component
public class AlreadyAccessRabbitMq extends AbstractRabbitMq {

    private static final String NAME = "ws-online-notice";

    public AlreadyAccessRabbitMq() {
        super(ExchangeTypes.FANOUT, NAME);
    }

    public void sendNotice(JSONObject data) {
        log.info("==》发送异常登录mq通知消息：tag: {}, sessionId: {}, login: {}", data.get("tag"), data.get("sessionId"), data);
        sendMessage(data, Duration.ofMinutes(1));
    }

    @RabbitListener(bindings =
    @QueueBinding(value = @Queue, exchange = @Exchange(value = NAME, type = ExchangeTypes.FANOUT, autoDelete = Exchange.TRUE)))
    public void receiveMessage(@Payload String body) {
        if (StrUtil.isBlank(body)) {
            return;
        }
        JSONObject message = JSON.parseObject(body);
        log.info("{} 接收异常登录消息======= {}", NAME, JSON.toJSONString(message));

        String tag = message.getString("tag");
        Map<String, Session> sessionMap = SessionCaches.getSessionMap(tag);
        if (MapUtil.isNotEmpty(sessionMap)) {
            sessionMap.values().forEach(session -> {
                if (!StrUtil.equals(session.id().asLongText(), message.getString("sessionId"))) {
                    if (!WsUseSceneEnum.WEB.eq(session.getAttribute("scene"))) {
                        session.sendText(Response.fail(ResponseStatus.ABNORMAL_ACCESS, "存在异常访问").toJSONString());
                    }
                }
            });
        }
    }
}
