package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.VTRequest;
import com.yunjivip.cloud.ws.gateway.model.response.VTResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * LT业务缓存
 */
@Component
@ConditionalOnBean(SessionCache.class)
public class VTCache {

    @Autowired
    private SessionCache sessionCache;

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, VtChannelSelectorVO> selectorVOCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .build(new CacheLoader<String, VtChannelSelectorVO>() {
                @Override
                public VtChannelSelectorVO load(String key) {
                    return null;
                }
            });

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, VTResponse> responseCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .build(new CacheLoader<String, VTResponse>() {
                @Override
                public VTResponse load(String key) {
                    return null;
                }
            });

    /**
     * sid开始的时间戳
     */
    private final LoadingCache<String, Long> startTimeCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Long>() {
                @Override
                public Long load(String key) {
                    return null;
                }
            });


    /**
     * 通过seq获取session
     */
    public Session getSession(String seq) {
        return sessionCache.getSession(seq);
    }

    /**
     * 通过sessionId获取请求实体
     */
    public VTRequest getRequest(String sessionId) {
        return (VTRequest) sessionCache.getRequest(sessionId);
    }

    /**
     * 通过sessionId获取请求实体
     */
    public VTRequest getRequestBySeq(String seq) {
        Session session = getSession(seq);
        return (VTRequest) sessionCache.getRequest(session.id().asLongText());
    }

    /**
     * 添加缓存
     */
    public void put(String seq, Session session, VTRequest request) {
        request.setSid(request.getSeq());
        sessionCache.putSessionAndRequest(request, session);
        responseCache.put(seq, request.toResponse(seq));
        started(seq);
    }

    /**
     * 添加缓存
     */
    public void putChannel(String seq, VtChannelSelectorVO vtChannelSelector) {
        selectorVOCache.put(seq, vtChannelSelector);
    }

    /**
     * 获取通道选择结果
     */
    public VtChannelSelectorVO getChannelSelectVO(String seq) {
        return selectorVOCache.getIfPresent(seq);
    }

    /**
     * 获取返回实体缓存
     */
    public VTResponse getResponse(String seq) {
        return responseCache.getIfPresent(seq);
    }

    /**
     * 通过sid刷新缓存
     */
    public void refresh(String seq) {
        startTimeCache.getIfPresent(seq);
        sessionCache.getSession(seq);
        selectorVOCache.getIfPresent(seq);
        responseCache.getIfPresent(seq);
    }

    /**
     * 通过sessionId移除缓存
     */
    public void remove(String seq) {
        sessionCache.remove(seq);
        startTimeCache.invalidate(seq);
        responseCache.invalidate(seq);
        selectorVOCache.getIfPresent(seq);
    }

    /**
     * 初始化时间
     */
    public void started(String seq) {
        startTimeCache.put(seq, System.currentTimeMillis());
    }
}
