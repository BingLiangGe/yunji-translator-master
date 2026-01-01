package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.SatsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.SatsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.SatsChannelSelectorVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/10
 */
@Component
@ConditionalOnBean(SessionCache.class)
public class SatsCache {

    @Autowired
    private SessionCache sessionCache;
    @Autowired
    private MonitorCache monitorCache;

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, SatsResponse> responseCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, SatsResponse>() {
                @Override
                public SatsResponse load(String key) {
                    return null;
                }
            });

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, SatsChannelSelectorVO> selectorVOCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, SatsChannelSelectorVO>() {
                @Override
                public SatsChannelSelectorVO load(String key) {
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
     * 请求断开消息
     */
    private final LoadingCache<String, SatsResponse> disconnectMsg = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, SatsResponse>() {
                @Override
                public SatsResponse load(String key) {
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
    public SatsRequest getRequest(String sessionId) {
        return (SatsRequest) sessionCache.getRequestOrStashCache(sessionId);
    }

    /**
     * 通过sid获取session
     *
     * @param sid 请求唯一标识
     * @return
     */
    public Session getSession(String sid) {
        return sessionCache.getSessionOrStashCache(sid);
    }

    /**
     * 添加缓存
     *
     * @param sid     系统生成的请求唯一标识
     * @param session ws通道id
     * @param request 请求实体
     * @param vo      通道选择对象
     */
    public void put(String sid, Session session, SatsRequest request, SatsChannelSelectorVO vo) {
        SatsResponse atsResponse = request.toResponse(sid);
        seqLockCache.put(request.getSeq(), Boolean.TRUE);
        selectorVOCache.put(request.getSid(), vo);
        responseCache.put(request.getSid(), atsResponse);
        sessionCache.putSessionAndRequest(request, session);
    }

    /**
     * 设置结束断开消息
     */
    public void putDisconnectMsg(SatsResponse response) {
        disconnectMsg.put(response.getSid(), response);
    }

    /**
     * 获取结束消息
     *
     * @param sid 请求唯一标识
     * @return
     */
    public SatsResponse getDisConnectMsg(String sid) {
        return disconnectMsg.getIfPresent(sid);
    }

    /**
     * 获取返回实体缓存
     *
     * @param sid 请求唯一标识
     * @return
     */
    public SatsResponse getResponse(String sid) {
        return responseCache.getIfPresent(sid);
    }

    /**
     * 获取通道选择结果
     *
     * @param sid 请求唯一标识
     * @return
     */
    public SatsChannelSelectorVO getChannelSelectVO(String sid) {
        return selectorVOCache.getIfPresent(sid);
    }

    /**
     * 重置替换通道选择结果
     *
     * @param sid 请求唯一标识
     * @return
     */
    public void replaceChannelSelectVO(String sid, SatsChannelSelectorVO vo) {
        selectorVOCache.put(sid, vo);
    }


    /**
     * 通过sessionId刷新缓存
     *
     * @param sid 请求唯一标识
     */
    public void refresh(String sid) {
        Session session = sessionCache.getSession(sid);
        SatsResponse ifPresent = responseCache.getIfPresent(sid);
        SatsRequest request = getRequest(session.id().asLongText());
        selectorVOCache.getIfPresent(sid);
        disconnectMsg.getIfPresent(sid);
        if (null != ifPresent && null != request) {
            seqLockCache.getIfPresent(ifPresent.getSeq());
            monitorCache.getRecord(request.getSeq());
        }
    }

    /**
     * 通过sessionId移除缓存
     *
     * @param sid       请求唯一标识
     */
    public void remove(String sid) {
        sessionCache.remove(sid);
        SatsResponse response = responseCache.getIfPresent(sid);
        if (null != response) {
            seqLockCache.invalidate(response.getSeq());
            monitorCache.remove(response.getSeq());
        }
        responseCache.invalidate(sid);
        selectorVOCache.invalidate(sid);
        disconnectMsg.invalidate(sid);
    }
}
