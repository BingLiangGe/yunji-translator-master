package com.yunjivip.cloud.ws.gateway.components.cache;

import cn.hutool.core.util.StrUtil;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.yunjivip.cloud.starter.websocket.pojo.Session;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SessionCaches 会话缓存
 * <p>
 * Created by mike on 2025/02/24
 */
public class SessionCaches {

    /**
     * tag -> sessionId: session缓存
     */
    private static final Cache<String, Map<String, Session>> tagSession = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE).build();

    /**
     * 缓存session
     */
    public static void putSession(Session session) {
        if (session.getTag() == null || !(session.isOpen() && session.isActive())) return;
        Map<String, Session> sessionMap = tagSession.getIfPresent(session.getTag());
        if (sessionMap == null) {
            sessionMap = new ConcurrentHashMap<>();
            tagSession.put(session.getTag(), sessionMap);
        }
        sessionMap.putIfAbsent(session.id().asLongText(), session);
    }

    /**
     * 获取tag下所有的session会话
     */
    public static Map<String, Session> getSessionMap(String tag) {
        if (tag == null) return Collections.emptyMap();
        Map<String, Session> sessionMap = Optional.ofNullable(tagSession.getIfPresent(tag)).orElseGet(Collections::emptyMap);
        sessionMap.entrySet().removeIf(entry -> {
            Session session = entry.getValue();
            return !(session.isOpen() && session.isActive()); // 移除已断开连接
        });
        return sessionMap;
    }

    /**
     * 获取所有的session会话
     */
    public static Map<String, Map<String, Session>> getAllSessions() {
        return tagSession.asMap();
    }

    /**
     * 获取sessionId的session会话
     */
    public static Session getSession(String sessionId) {
        for (Map<String, Session> sessionMap : tagSession.asMap().values()) {
            for (Session session : sessionMap.values()) {
                if (session.id().asLongText().equals(sessionId) && session.isOpen() && session.isActive()) {
                    return session;
                }
            }
        }
        return null;
    }

    /**
     * 关闭指定 session
     */
    public static void cleanSession(Session session) {
        if (session == null || StrUtil.isBlank(session.getTag())) {
            return;
        }
        for (Map.Entry<String, Map<String, Session>> sessionMapEntry : tagSession.asMap().entrySet()) {
            Map<String, Session> sessionMap = sessionMapEntry.getValue();
            for (Session cacheSession : sessionMap.values()) {
                if (cacheSession.id().equals(session.id())) {
                    sessionMap.remove(session.id().asLongText());
                }
            }
            if (sessionMap.isEmpty()) {
                tagSession.invalidate(sessionMapEntry.getKey());
            }
        }
    }

    /**
     * 关闭所有session
     */
    public static void closeAllSession() {
        tagSession.asMap().values().stream()
                .flatMap(it -> it.values().stream())
                .forEach(session -> {
                    if (session.isOpen()) {
                        session.close();
                    }
                });
        tagSession.invalidateAll();
    }
}
