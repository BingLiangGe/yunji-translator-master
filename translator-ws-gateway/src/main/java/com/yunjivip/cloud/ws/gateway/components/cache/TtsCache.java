package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.TtsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.TtsResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * TTS业务缓存
 *
 * @author: X-TAN
 * @date: 2021-05-19 16:04
 */
@Slf4j
@Component
@ConditionalOnBean(SessionCache.class)
public class TtsCache {

    @Autowired
    private SessionCache sessionCache;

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
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, TtsResponse> responseCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, TtsResponse>() {
                @Override
                public TtsResponse load(String key) {
                    return null;
                }
            });

    /**
     * 缓存请求对象容器，在通道切换时使用
     */
    private final LoadingCache<String, TtsRequest> requestCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, TtsRequest>() {
                @Override
                public TtsRequest load(String key) throws Exception {
                    return null;
                }
            });

    /**
     * 用于存储已经被定义为不支持TTS语音合成的通道信息
     */
    private final LoadingCache<Integer, List<String>> filterLanguageCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(1, TimeUnit.SECONDS)
            .build(new CacheLoader<Integer, List<String>>() {
                @Override
                public List<String> load(Integer key) throws Exception {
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
    public void put(String sid, Session session, TtsRequest request) {
        TtsResponse ttsResponse = request.toResponse(sid);
        seqLockCache.put(request.getSeq(), Boolean.TRUE);
        requestCache.put(request.getSid(), request);
        responseCache.put(request.getSid(), ttsResponse);
        sessionCache.putSession(sid, session);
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
    public TtsResponse getResponse(String sid) {
        return responseCache.getIfPresent(sid);
    }


    /**
     * 通过sessionId移除缓存
     *
     * @param sid
     */
    public void remove(String sid) {
        TtsRequest request = requestCache.getIfPresent(sid);
        if (request != null) {
            seqLockCache.invalidate(request.getSeq());
        }
        requestCache.invalidate(sid);
        responseCache.invalidate(sid);
        sessionCache.removeSession(sid);
    }

    /**
     * 通过sid缓存请求对象
     *
     * @param sid
     * @param request
     */
    public void putRequest(String sid, TtsRequest request) {
        requestCache.put(sid, request);
    }

    public TtsRequest getRequest(String sid) {
        return requestCache.getIfPresent(sid);
    }

    /**
     * 通过sid从缓存中删除请求对象
     *
     * @param sid
     */
    public void removeRequest(String sid) {
        requestCache.invalidate(sid);
    }

    /**
     * 将需要过滤的通道添加到缓存中
     *
     * @param langId
     * @param channelCode
     */
    public void putFilter(Integer langId, String channelCode) {
        List<String> ifPresent = filterLanguageCache.getIfPresent(langId);
        if (ifPresent == null) {
            ifPresent = new ArrayList<>();
        }
        ifPresent.add(channelCode);
        filterLanguageCache.put(langId, ifPresent);
    }


    /**
     * @Author ethon
     * @Description 判断该语言ID是否存在过滤缓存中
     * @Date 2023/10/9  6:25 PM
     **/
    public boolean isFilter(Integer langId, String channelCode) {
        List<String> ifPresent = filterLanguageCache.getIfPresent(langId);
        if (ifPresent == null) {
            return true;
        }
        for (String s : ifPresent) {
            if (StringUtils.equals(s, channelCode)) {
                log.error("判断该语言ID是否存在过滤缓存中循环:{},{},{}", langId, s, channelCode);
                return false;
            }
        }
        return true;
    }

}
