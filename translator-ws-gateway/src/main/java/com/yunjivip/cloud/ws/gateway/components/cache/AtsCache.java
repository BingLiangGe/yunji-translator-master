package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.AtsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.AtsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.AtsChannelSelectorVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Asr业务缓存
 *
 * @author: X-TAN
 * @date: 2021-05-11 10:05
 */
@Component
@ConditionalOnBean(SessionCache.class)
public class AtsCache {

    @Autowired
    private SessionCache sessionCache;
    @Autowired
    private MonitorCache monitorCache;

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, AtsResponse> responseCache = CacheBuilder.newBuilder().maximumSize(Integer.MAX_VALUE).expireAfterAccess(120, TimeUnit.SECONDS).build(new CacheLoader<String, AtsResponse>() {
        @Override
        public AtsResponse load(String key) {
            return null;
        }
    });

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, AtsChannelSelectorVO> selectorVOCache = CacheBuilder.newBuilder().maximumSize(Integer.MAX_VALUE).expireAfterAccess(120, TimeUnit.SECONDS).build(new CacheLoader<String, AtsChannelSelectorVO>() {
        @Override
        public AtsChannelSelectorVO load(String key) {
            return null;
        }
    });

    /**
     * seq-lock 保存seq
     */
    private final LoadingCache<String, Boolean> seqLockCache = CacheBuilder.newBuilder().maximumSize(Integer.MAX_VALUE).expireAfterAccess(120, TimeUnit.SECONDS).build(new CacheLoader<String, Boolean>() {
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
    public AtsRequest getRequest(String sessionId) {
        return (AtsRequest) sessionCache.getRequest(sessionId);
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
     * @Author face
     * @Description 通过sit获取sessinoID
     * @Date 2021/11/9
     **/
    public String getSessionId(String sid) {
        Session session = sessionCache.getSession(sid);
        if (session == null) {
            return null;
        }
        String sessionId = session.id().asLongText();
        return sessionId;
    }

    /**
     * 添加缓存
     *
     * @param sid     系统生成的请求唯一标识
     * @param session ws通道id
     * @param request 请求实体
     * @param vo      通道选择对象
     */
    public void put(String sid, Session session, AtsRequest request, AtsChannelSelectorVO vo) {
        AtsResponse atsResponse = request.toResponse(sid);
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
    public AtsResponse getResponse(String sid) {
        return responseCache.getIfPresent(sid);
    }

    /**
     * 获取通道选择结果
     *
     * @param sid 请求唯一标识
     * @return
     */
    public AtsChannelSelectorVO getChannelSelectVO(String sid) {
        return selectorVOCache.getIfPresent(sid);
    }


    /**
     * 通过sessionId刷新缓存
     *
     * @param sid 请求唯一标识
     */
    public void refresh(String sid) {
        sessionCache.getSession(sid);
        AtsResponse ifPresent = responseCache.getIfPresent(sid);
        if (null != ifPresent) {
            seqLockCache.getIfPresent(ifPresent.getSeq());
            monitorCache.getRecord(ifPresent.getSeq());
        }
    }

    /**
     * 通过sessionId移除缓存
     *
     * @param sid       请求唯一标识
     */
    public void remove(String sid) {
        sessionCache.remove(sid);
        AtsResponse ifPresent = responseCache.getIfPresent(sid);
        if (null != ifPresent) {
            seqLockCache.invalidate(ifPresent.getSeq());
            monitorCache.remove(ifPresent.getSeq());
        }
        responseCache.invalidate(sid);
        selectorVOCache.invalidate(sid);

    }
}
