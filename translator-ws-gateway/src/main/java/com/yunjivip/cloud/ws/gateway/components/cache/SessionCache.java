package com.yunjivip.cloud.ws.gateway.components.cache;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import com.yunjivip.cloud.ws.gateway.model.request.MatsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Session缓存
 *
 * @author: X-TAN
 * @date: 2021-05-11 10:08
 */
@Slf4j
@Component
public class SessionCache {

    /**
     * sid -> session缓存
     */
    private final LoadingCache<String, Session> sessionCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Session>() {
                @Override
                public Session load(String key) {
                    return null;
                }
            });

    /**
     * SessionId -> seq
     */
    private final LoadingCache<String, BaseRequest> baseRequestCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .build(new CacheLoader<String, BaseRequest>() {
                @Override
                public BaseRequest load(String key) {
                    return null;
                }
            });

    /**
     * SessionId -> response
     */
    private final LoadingCache<String, BaseResponse> baseResponseCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, BaseResponse>() {
                @Override
                public BaseResponse load(String key) {
                    return null;
                }
            });

    /**
     * sid -> session缓存 end结束后暂存区
     */
    private final LoadingCache<String, Session> stashSessionCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(20, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Session>() {
                @Override
                public Session load(String key) {
                    return null;
                }
            });

    /**
     * SessionId -> seq end结束后暂存区
     */
    private final LoadingCache<String, BaseRequest> stashBaseRequestCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(20, TimeUnit.SECONDS)
            .build(new CacheLoader<String, BaseRequest>() {
                @Override
                public BaseRequest load(String key) {
                    return null;
                }
            });

    /**
     * 缓存session与请求参数实体
     *
     * @param request
     * @param session
     */
    protected synchronized void putSessionAndRequest(BaseRequest request, Session session) {
        sessionCache.put(request.getSid(), session);
        log.info("缓存session与请求参数实体,sid:{},sessionId:{},data:{}", request.getSid(), session.id().asLongText(), JSON.toJSONString(request));
        baseRequestCache.put(session.id().asLongText(), request);
    }

    /**
     * 缓存session与请求参数实体
     */
    protected synchronized void putSessionAndRequestAndResponse(BaseRequest request, BaseResponse response, Session session) {
        sessionCache.put(request.getSid(), session);
        log.info("缓存session与请求参数实体,sid:{},sessionId:{},data:{}", request.getSid(), session.id().asLongText(), JSON.toJSONString(request));
        baseResponseCache.put(session.id().asLongText(), response);
        baseRequestCache.put(session.id().asLongText(), request);
    }


    /**
     * 缓存切片形式的请求参数实体
     *
     * @param request
     * @param session
     */
    protected void putMergerSessionAndRequest(MatsRequest request, Session session) {
        sessionCache.put(request.getMergerId(), session);
        log.info("缓存session与请求参数实体：{},{},{}", request.getMergerId(), session.id().asLongText(), JSON.toJSONString(request));
        baseRequestCache.put(session.id().asLongText(), request);
    }

    /**
     * 只缓存session
     *
     * @param sid
     * @param session
     */
    protected void putSession(String sid, Session session) {
        sessionCache.put(sid, session);
    }

    /**
     * 转移到暂存区
     *
     * @param sid
     */
    public void moveStashCache(String sid) {
        Session session = getSession(sid);
        BaseRequest request;
        if (session != null && (request = getRequest(session.id().asLongText())) != null) {
            stashSessionCache.put(sid, session);
            stashBaseRequestCache.put(session.id().asLongText(), request);
            removeSession(sid);
            removeRequest(session.id().asLongText());
        }
    }

    /**
     * 通过sid获取session
     *
     * @param sid
     * @return
     */
    public Session getSession(String sid) {
        return sessionCache.getIfPresent(sid);
    }

    /**
     * 通过sid获取session，取不到从暂存区取
     *
     * @param sid
     * @return
     */
    public Session getSessionOrStashCache(String sid) {
        return Optional.ofNullable(getSession(sid))
                .orElseGet(() -> stashSessionCache.getIfPresent(sid));
    }

    /**
     * 获取设备配置
     */
    public JSONObject getDeviceConfig(String sid) {
        Session session = getSessionOrStashCache(sid);
        if (session == null) return new JSONObject();
        return Optional.ofNullable(session.getDeviceConfig()).orElseGet(JSONObject::new);
    }

    /**
     * 获取所有的session
     * @return
     */
    public Map<String, Session> getAllSession() {
        return sessionCache.asMap();
    }

    /**
     * 通过sessionId获取请求实体缓存
     */
    public BaseRequest getBaseRequest(String sessionId) {
        return baseRequestCache.getIfPresent(sessionId);
    }

    /**
     * 通过sessionId获取请求实体
     *
     * @param sessionId
     * @return
     */
    public BaseRequest getRequest(String sessionId) {
        return baseRequestCache.getIfPresent(sessionId);
    }

    /**
     * 通过sessionId获取请求实体，取不到从暂存区取
     */
    public BaseRequest getRequestOrStashCache(String sessionId) {
        return Optional.ofNullable(getRequest(sessionId))
                .orElseGet(() -> stashBaseRequestCache.getIfPresent(sessionId));
    }

    /**
     * 通过sid获取请求实体
     *
     * @return
     */
    public BaseRequest getRequestBySid(String sid) {
        Session session = getSessionOrStashCache(sid);
        if (session != null) {
            return getRequestOrStashCache(session.id().asLongText());
        }
        return null;
    }

    /**
     * 通过sessionId获取请求实体
     *
     * @param sessionId
     * @return
     */
    public BaseResponse getResponse(String sessionId) {
        return baseResponseCache.getIfPresent(sessionId);
    }

    /**
     * 通过sid移除session
     *
     * @param sid
     */
    protected void removeSession(String sid) {
        sessionCache.invalidate(sid);
    }

    /**
     * 通过sessionId移除请求实体缓存
     *
     * @param sessionId
     */
    protected void removeRequest(String sessionId) {
        baseRequestCache.invalidate(sessionId);
    }

    /**
     * 通过sessionId移除请求实体缓存
     *
     * @param sessionId
     */
    protected void removeResponse(String sessionId) {
        baseResponseCache.invalidate(sessionId);
    }

    /**
     * 移除session，request，response
     *
     * @param sid
     */
    protected void remove(String sid) {
        Session session = getSession(sid);
        if (session != null) {
            removeRequest(session.id().asLongText());
            removeResponse(session.id().asLongText());
            removeSession(sid);
        }
        removeStashCache(sid);
    }

    /**
     * 移除暂存区缓存
     *
     * @param sid
     */
    protected void removeStashCache(String sid) {
        Session session = stashSessionCache.getIfPresent(sid);
        if (session != null) {
            stashSessionCache.invalidate(sid);
            stashBaseRequestCache.invalidate(session.id().asLongText());
        }
    }
}
