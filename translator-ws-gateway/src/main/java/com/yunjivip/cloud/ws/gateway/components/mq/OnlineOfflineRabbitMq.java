package com.yunjivip.cloud.ws.gateway.components.mq;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.stereotype.Component;

/**
 * 在线离线mq采集
 * <p>
 * Created by mike on 2024/11/20
 *
 * @see AbstractRabbitMq
 */
@Component
public class OnlineOfflineRabbitMq extends AbstractRabbitMq {

    private static final String NAME = "online-offline";

    public OnlineOfflineRabbitMq() {
        super(ExchangeTypes.FANOUT, NAME);
    }

    /**
     * 连接打开
     */
    public void sendOnOpen(Session session) {
        sendCollectionMsg(session, true);
    }

    /**
     * 连接关闭
     */
    public void sendOnClose(Session session) {
        sendCollectionMsg(session, false);
    }

    private void sendCollectionMsg(Session session, boolean online) {
        if (session.getTag() == null) return;
        JSONObject data = new JSONObject();
        data.put("sessionId", session.id().asLongText());
        data.put("online", online);
        data.put("timestamp", System.currentTimeMillis());
        data.put("ip", session.getIp());
        data.put("tag", session.getTag());
        data.put("appId", session.getAppId());
        data.put("appBizId", session.getAttribute("appBizId"));
        data.put("func", session.getFunc());
        data.put("userId", session.getUserId());
        if (!online) {
            // 关闭原因
            data.put("closeReason", session.getAttribute(Session.CLOSE_REASON));
        }
        rabbitTemplate.convertAndSend(exchange.getName(), NAME, data.toString());
    }
}
