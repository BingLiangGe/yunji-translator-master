package com.yunjivip.cloud.ws.gateway.event.subscriber;


import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsUseSceneEnum;
import com.yunjivip.cloud.core.event.EventSubscriber;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.starter.websocket.pojo.CloseReason;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCaches;
import com.yunjivip.cloud.ws.gateway.components.mq.AlreadyAccessRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.mq.OnlineOfflineRabbitMq;
import com.yunjivip.cloud.ws.gateway.event.model.SessionEvent;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * SessionEventListener session事件监听器
 * <p>
 * Created by mike on 2025/03/02
 */
@Component
public class SessionEventSubscriber implements EventSubscriber<SessionEvent>, DisposableBean {

    @Autowired
    private OnlineOfflineRabbitMq onlineOfflineRabbitMq;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private AlreadyAccessRabbitMq alreadyAccessRabbitMq;

    /**
     * 在线离线统计
     */
    @Override
    public void accept(SessionEvent event) {
        // 在线离线相关
        onlineOffline(event);
        // 鉴权相关
        authTokenInfo(event);
    }

    private void onlineOffline(SessionEvent event) {
        if (event.isOnOpen()) {
            onlineOfflineRabbitMq.sendOnOpen(event.getSession());
        }
        if (event.isOnClose()) {
            onlineOfflineRabbitMq.sendOnClose(event.getSession());
        }
    }

    private void authTokenInfo(SessionEvent event) {
        if (event.isOnOpen()) {
            Session session = event.getSession();
            WsUseSceneEnum scene = WsUseSceneEnum.find(session.getAttribute("scene"));
            if (scene == WsUseSceneEnum.WEB) {
                return;
            }
            JSONObject login = new JSONObject();
            login.put("sessionId", session.id().asLongText());
            login.put("tag", session.getTag());
            login.put("ip", session.getIp());
            login.put("appId", session.getAppId());
            login.put("appBizId", session.getAttribute("appBizId"));
            login.put("func", session.getFunc());
            login.put("businessType", session.getBusinessType());
            login.put("scene", session.getAttribute("scene"));
            login.put("time", new Date((long) session.getAttribute(Session.CONNECTED_TIME)));

            JSONArray records = (JSONArray) redisTemplate.opsForHash().get(RedisPrefixKey.APP_WS_ONLINE, session.getTag());
            // 判断是否有已在线记录/并且是踢人的场景, 返回消息提示，但是不阻断后续流程
            if (CollUtil.isNotEmpty(records) && scene != WsUseSceneEnum.NO_KICK) {
                alreadyAccessRabbitMq.sendNotice(login); // 发送mq通知所有节点ws
                session.sendText(Response.fail(ResponseStatus.ALREADY_ACCESS, "已存在访问").toJSONString());
            }
            // 缓存在线记录
            records = Optional.ofNullable(records).orElseGet(JSONArray::new);
            redisTemplate.opsForHash().put(RedisPrefixKey.APP_WS_ONLINE, session.getTag(), records.fluentAdd(login));
        }
        if (event.isOnClose()) {
            cleanTagOnlineRecord(event.getSession());
        }
    }

    // 清除在线记录
    private void cleanTagOnlineRecord(Session session) {
        if (session.getTag() != null) {
            if (WsUseSceneEnum.WEB.eq(session.getAttribute("scene"))) {
                return;
            }
            JSONArray records = (JSONArray) redisTemplate.opsForHash().get(RedisPrefixKey.APP_WS_ONLINE, session.getTag());
            if (Objects.nonNull(records)) {
                records.removeIf(it -> {
                    JSONObject login = (JSONObject) it;
                    return session.id().asLongText().equals(login.get("sessionId"));
                });
                if (CollUtil.isNotEmpty(records)) {
                    redisTemplate.opsForHash().put(RedisPrefixKey.APP_WS_ONLINE, session.getTag(), records);
                } else {
                    redisTemplate.opsForHash().delete(RedisPrefixKey.APP_WS_ONLINE, session.getTag());
                }
            }
        }
    }

    @Override
    public void destroy() {
        SessionCaches.getAllSessions()
                .forEach((tag, sessions) ->
                        sessions.values().forEach(this::cleanTagOnlineRecord));
    }
}
