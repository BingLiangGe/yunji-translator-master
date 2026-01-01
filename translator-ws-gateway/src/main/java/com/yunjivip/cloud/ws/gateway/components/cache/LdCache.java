package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.LdRequest;
import com.yunjivip.cloud.ws.gateway.model.response.LdResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class LdCache {

    @Autowired
    private SessionCache sessionCache;

    public LoadingCache<String, Boolean> seqLockCache = CacheBuilder.newBuilder().expireAfterAccess(10, TimeUnit.SECONDS).maximumSize(Integer.MAX_VALUE).build(new CacheLoader<String, Boolean>() {
        @Override
        public Boolean load(String key) {
            return null;
        }
    });

    public LoadingCache<String, LdRequest> requestCache = CacheBuilder.newBuilder().expireAfterAccess(10, TimeUnit.SECONDS).maximumSize(Integer.MAX_VALUE).build(new CacheLoader<String, LdRequest>() {
        @Override
        public LdRequest load(String key) {
            return null;
        }
    });

    public LoadingCache<String, LdResponse> responseCache = CacheBuilder.newBuilder().expireAfterAccess(10, TimeUnit.SECONDS).maximumSize(Integer.MAX_VALUE).build(new CacheLoader<String, LdResponse>() {
        @Override
        public LdResponse load(String key) {
            return null;
        }
    });


    public void putSessionAndRequest(LdRequest request, Session session) {
        sessionCache.putSession(request.getSid(), session);
        seqLockCache.put(request.getSeq(), true);
        requestCache.put(request.getSid(), request);
        responseCache.put(request.getSid(), request.toResponse());
    }

    public LdRequest getRequest(String sid) {
        return requestCache.getIfPresent(sid);
    }

    public Session getSession(String sid) {
        return sessionCache.getSession(sid);
    }

    public LdResponse getResponse(String sid) {
        return responseCache.getIfPresent(sid);
    }

    public boolean hasSeq(String seq) {
        return null != seqLockCache.getIfPresent(seq);
    }

    public void remove(String sid) {
        sessionCache.removeSession(sid);
        seqLockCache.invalidate(sid);
        requestCache.invalidate(sid);
        responseCache.invalidate(sid);
    }
}
