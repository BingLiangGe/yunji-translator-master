package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.TsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.TsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.TsChannelSelectorVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Ts业务缓存
 *
 * @author: X-TAN
 * @date: 2021-05-14 14:01
 */
@Component
@ConditionalOnBean(SessionCache.class)
public class TsCache {

    @Autowired
    private SessionCache sessionCache;

    /**
     * 缓存请求对象的容器
     */
    private final LoadingCache<String, TsRequest> requestCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, TsRequest>() {
                @Override
                public TsRequest load(String key) {
                    return null;
                }
            });

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, TsResponse> responseCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, TsResponse>() {
                @Override
                public TsResponse load(String key) {
                    return null;
                }
            });

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, TsChannelSelectorVO> selectorVOCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(5, TimeUnit.SECONDS)
            .build(new CacheLoader<String, TsChannelSelectorVO>() {
                @Override
                public TsChannelSelectorVO load(String key) {
                    return null;
                }
            });

    /**
     * seq-lock 保存seq
     */
    private final LoadingCache<String, Boolean> seqLockCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Boolean>() {
                @Override
                public Boolean load(String key) {
                    return null;
                }
            });

    /**
     * 通过sid获取session
     *
     * @param sid
     * @return
     */
    public Session getSession(String sid) {
        return sessionCache.getSession(sid);
    }

    /**
     * 添加缓存
     *
     * @param sid     系统生成的请求唯一标识
     * @param session 客户端session
     * @param request 请求参数实体
     */
    public void put(String sid, Session session, TsRequest request, TsChannelSelectorVO vo) {
        TsResponse ttResponse = request.toResponse(sid);
        seqLockCache.put(request.getSeq(), Boolean.TRUE);
        requestCache.put(request.getSid(), request);
        responseCache.put(request.getSid(), ttResponse);
        sessionCache.putSession(request.getSid(), session);
        selectorVOCache.put(request.getSid(), vo);
    }

    /**
     * 是否存在某个seq
     *
     * @return
     */
    public boolean hasSeq(String seq) {
        return null != seqLockCache.getIfPresent(seq);
    }

    /**
     * 获取返回实体缓存
     *
     * @param sid
     * @return
     */
    public TsResponse getResponse(String sid) {
        return responseCache.getIfPresent(sid);
    }

    public TsRequest getRequest(String sid) {
        return requestCache.getIfPresent(sid);
    }

    public TsChannelSelectorVO getSelectorVO(String sid) {
        return selectorVOCache.getIfPresent(sid);
    }

    /**
     * 通过sessionId移除缓存
     *
     * @param sid
     */
    public void remove(String sid) {
        TsResponse response = getResponse(sid);
        if (null != response) {
            seqLockCache.invalidate(response.getSeq());
        }
        sessionCache.removeSession(sid);
        requestCache.invalidate(sid);
        responseCache.invalidate(sid);
        selectorVOCache.invalidate(sid);
    }
}
