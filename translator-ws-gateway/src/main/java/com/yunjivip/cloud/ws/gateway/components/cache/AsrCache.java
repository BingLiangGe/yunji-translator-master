package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.AsrRequest;
import com.yunjivip.cloud.ws.gateway.model.response.AsrResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Asr业务缓存
 *
 * @author: X-TAN
 * @date: 2021-05-11 10:05
 */
@Component
@ConditionalOnBean(SessionCache.class)
public class AsrCache {

    @Autowired
    private SessionCache sessionCache;
    @Autowired
    private MonitorCache monitorCache;

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, AsrResponse> responseCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, AsrResponse>() {
                @Override
                public AsrResponse load(String key) {
                    return null;
                }
            });

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, AsrChannelSelectorVO> selectorVOCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, AsrChannelSelectorVO>() {
                @Override
                public AsrChannelSelectorVO load(String key) {
                    return null;
                }
            });

    /**
     * 用户缓存一次完整 从 Start -> Doing -> End 产生的所有数据
     */
    private final LoadingCache<String, List<byte[]>> audioCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            //访问后10秒失效
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, List<byte[]>>() {
                @Override
                public List<byte[]> load(String key) throws Exception {
                    return null;
                }
            });


    /**
     * 缓存ASR识别失败的通道信息，用于下一次选举时过滤
     */
    private final LoadingCache<Integer, List<String>> filterLanguageChannelCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            //访问后30分钟失效
            .expireAfterAccess(5, TimeUnit.SECONDS)
            .build(new CacheLoader<Integer, List<String>>() {
                @Override
                public List<String> load(Integer key) throws Exception {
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
     * sid asr 开始的时间戳
     */
    private final LoadingCache<String, Long> startTimeCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Long>() {
                @Override
                public Long load(String key) {
                    return null;
                }
            });


    /**
     * 是否存在某个seq,DCL 防止seq并发请求
     *
     * @return
     */
    public Boolean hasSeq(String seq) {
        return null != seqLockCache.getIfPresent(seq);
    }

    /**
     * 通过seq获取session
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
     * 通过sessionId获取请求实体
     *
     * @param sessionId 请求唯一标识
     * @return
     */
    public AsrRequest getRequest(String sessionId) {
        return (AsrRequest) sessionCache.getRequest(sessionId);
    }

    /**
     * 通过sid获取请求实体
     *
     * @param sid
     * @return
     */
    public AsrRequest getRequestBySid(String sid) {
        return (AsrRequest) sessionCache.getRequestBySid(sid);
    }

    /**
     * 添加缓存
     *
     * @param sid     系统生成的请求唯一标识
     * @param session session对象
     * @param request 请求对象
     * @param vo      通道选择对象
     */
    public void put(String sid, Session session, AsrRequest request, AsrChannelSelectorVO vo) {
        AsrResponse asrResponse = request.toResponse(sid, vo.getTranslator());
        seqLockCache.put(request.getSeq(), Boolean.TRUE);
        sessionCache.putSessionAndRequest(request, session);
        selectorVOCache.put(request.getSid(), vo);
        responseCache.put(request.getSid(), asrResponse);
    }

    /**
     * 获取返回实体缓存
     *
     * @param sid 唯一标识
     * @return
     */
    public AsrResponse getResponse(String sid) {
        return responseCache.getIfPresent(sid);
    }

    /**
     * 获取通道选择结果
     *
     * @param sid 唯一标识
     * @return
     */
    public AsrChannelSelectorVO getChannelSelectVO(String sid) {
        return selectorVOCache.getIfPresent(sid);
    }


    /**
     * 通过sid刷新缓存
     *
     * @param sid 唯一标识
     */
    public void refresh(String sid) {
        startTimeCache.getIfPresent(sid);
        sessionCache.getSession(sid);
        AsrResponse ifPresent = responseCache.getIfPresent(sid);
        if (null != ifPresent) {
            seqLockCache.getIfPresent(ifPresent.getSeq());
            monitorCache.getRecord(ifPresent.getSeq());
        }
    }

    /**
     * 通过sessionId移除缓存
     *
     * @param sid 唯一标识
     */
    public void remove(String sid) {
        sessionCache.remove(sid);
        startTimeCache.invalidate(sid);
        AsrResponse response = responseCache.getIfPresent(sid);
        if (null != response) {
            seqLockCache.invalidate(response.getSeq());
        }
        responseCache.invalidate(sid);
    }

    /**
     * 添加过滤通道缓存
     *
     * @param langId      语言ID
     * @param channelCode 通道Code
     */
    public void putFilter(Integer langId, String channelCode) {
        List<String> ifPresent = filterLanguageChannelCache.getIfPresent(langId);
        if (ifPresent == null) {
            ifPresent = new ArrayList<>();
        }
        ifPresent.add(channelCode);
        filterLanguageChannelCache.put(langId, ifPresent);
    }

    /**
     * 判断语言跟通道是否需要过滤
     *
     * @param langId      语言ID
     * @param channelCode 通道Code
     * @return
     */
    public boolean isFilter(Integer langId, String channelCode) {
        List<String> ifPresent = filterLanguageChannelCache.getIfPresent(langId);
        if (ifPresent == null) {
            return true;
        }
        for (String s : ifPresent) {
            if (StringUtils.equals(s, channelCode)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 将绑定sid 的整段话缓存起来
     *
     * @param sid
     * @param bytes
     */
    public void addAuditBytes(String sid, byte[] bytes) {
        List<byte[]> ifPresent = audioCache.getIfPresent(sid);
        if (ifPresent == null) {
            ifPresent = new LinkedList<>();
        }
        ifPresent.add(bytes);
        audioCache.put(sid, ifPresent);
    }

    /**
     * 获取绑定sid的整段音频流字节
     *
     * @param sid
     * @return
     */
    public List<byte[]> getAuditBytes(String sid) {
        return audioCache.getIfPresent(sid);
    }

    /**
     * 初始化时间
     *
     * @param sid
     */
    public void started(String sid) {
        startTimeCache.put(sid, System.currentTimeMillis());
    }

    /**
     * 获取ASR使用时间
     *
     * @param sid
     * @return
     */
    public Long getAsrUsageDuration(String sid) {
        Long startTime = startTimeCache.getIfPresent(sid);
        if (Objects.isNull(startTime)) {
            return null;
        }
        return (System.currentTimeMillis() - startTime) / 1000L;
    }


}
