package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.CtRequest;
import com.yunjivip.cloud.ws.gateway.model.response.CtResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.CtChannelSelectorVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Ct Cache
 * <p>
 * Created by mike on 2025/04/25
 */
@Component
@ConditionalOnBean(SessionCache.class)
public class CtCache {

    @Autowired
    private SessionCache sessionCache;

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, CtResponse> responseCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, CtResponse>() {
                @Override
                public CtResponse load(String key) {
                    return null;
                }
            });

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, CtChannelSelectorVO> selectorVOCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, CtChannelSelectorVO>() {
                @Override
                public CtChannelSelectorVO load(String key) {
                    return null;
                }
            });

    /**
     * seq-lock 保存seq
     */
    private final LoadingCache<String, Boolean> seqLockCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(20, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Boolean>() {
                @Override
                public Boolean load(String key) {
                    return null;
                }
            });

    /**
     * 是否存在某个seq
     *
     * @return
     */
    public Boolean hasSeq(String seq) {
        return null != seqLockCache.getIfPresent(seq);
    }

    /**
     * 通过sessionId获取请求参数实体
     *
     * @param sessionId ws通道id
     * @return
     */
    public CtRequest getRequest(String sessionId) {
        return (CtRequest) sessionCache.getRequest(sessionId);
    }

    /**
     * 通过sid获取session
     *
     * @param sid 请求唯一标识
     * @return
     */
    public Session getSession(String sid) {
        return sessionCache.getSession(sid);
    }

    /**
     * 添加缓存
     *
     * @param sid     系统生成的请求唯一标识
     * @param session ws通道id
     * @param request 请求实体
     * @param vo      通道选择对象
     */
    public void put(String sid, Session session, CtRequest request, CtChannelSelectorVO vo) {
        CtResponse atsResponse = request.toResponse(sid);
        seqLockCache.put(request.getSeq(), Boolean.TRUE);
        selectorVOCache.put(request.getSid(), vo);
        responseCache.put(request.getSid(), atsResponse);
        sessionCache.putSessionAndRequest(request, session);
    }


    /**
     * 获取返回实体缓存
     *
     * @param sid 请求唯一标识
     * @return
     */
    public CtResponse getResponse(String sid) {
        return responseCache.getIfPresent(sid);
    }

    /**
     * 获取通道选择结果
     *
     * @param sid 请求唯一标识
     * @return
     */
    public CtChannelSelectorVO getChannelSelectVO(String sid) {
        return selectorVOCache.getIfPresent(sid);
    }


    /**
     * 通过sessionId刷新缓存
     *
     * @param sid 请求唯一标识
     */
    public void refresh(String sid) {
        Session session = sessionCache.getSession(sid);
        CtResponse ifPresent = responseCache.getIfPresent(sid);
        CtRequest request = getRequest(session.id().asLongText());
        selectorVOCache.getIfPresent(sid);
        if (null != ifPresent && null != request) {
            seqLockCache.getIfPresent(ifPresent.getSeq());
        }
    }

    /**
     * 通过sessionId移除缓存
     *
     * @param sid       请求唯一标识
     */
    public void remove(String sid) {
        sessionCache.remove(sid);
        CtResponse ifPresent = responseCache.getIfPresent(sid);
        if (null != ifPresent) seqLockCache.invalidate(ifPresent.getSeq());
    }
}
