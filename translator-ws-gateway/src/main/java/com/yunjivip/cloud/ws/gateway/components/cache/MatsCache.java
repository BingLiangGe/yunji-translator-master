package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.MatsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.MatsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.MatsChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/19
 */
@Slf4j
@Component
@ConditionalOnBean(SessionCache.class)
public class MatsCache {

    @Autowired
    private SessionCache sessionCache;
    @Autowired
    private MonitorCache monitorCache;

    private ConcurrentHashMap<String, String> sidMergerMap = new ConcurrentHashMap<>();

    //用户保存整个会话所有语音是否识别完成的状态   mergerId -> {sid -> true}
    private ConcurrentHashMap<String, ConcurrentHashMap<String, Boolean>> sessionEndMap = new ConcurrentHashMap<>();

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, MatsResponse> responseCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, MatsResponse>() {
                @Override
                public MatsResponse load(String key) {
                    return null;
                }
            });

    /**
     * 用于存储ASR中间结果的集合容器
     */
    private final LoadingCache<String, ConcurrentHashMap<Long, String>> asrCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, ConcurrentHashMap<Long, String>>() {
                @Override
                public ConcurrentHashMap<Long, String> load(String key) throws Exception {
                    return null;
                }
            });

    /**
     * 缓存返回结果对象的容器
     */
    private final LoadingCache<String, MatsChannelSelectorVO> selectorVOCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, MatsChannelSelectorVO>() {
                @Override
                public MatsChannelSelectorVO load(String key) {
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
    public MatsRequest getRequest(String sessionId) {
        return (MatsRequest) sessionCache.getRequest(sessionId);
    }

    /**
     * 通过sid获取session
     *
     * @param sid 请求唯一标识
     * @return
     */
    public Session getSession(String sid) {
        String mergerId = sidMergerMap.get(sid);
        return sessionCache.getSession(mergerId);
    }


    /**
     * @Author face
     * @Description 通过sit获取sessinoID
     * @Date 2021/11/9
     **/
    public String getSessionId(String sid) {
        String mergerId = sidMergerMap.get(sid);
        Session session = sessionCache.getSession(mergerId);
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
    public void put(String sid, Session session, MatsRequest request, MatsChannelSelectorVO vo) {
        MatsResponse matsResponse = request.toResponse(sid, request.getMergerId());
        sidMergerMap.put(sid, request.getMergerId());
        seqLockCache.put(request.getSeq(), Boolean.TRUE);
        selectorVOCache.put(request.getMergerId(), vo);
        responseCache.put(request.getMergerId(), matsResponse);
        sessionCache.putMergerSessionAndRequest(request, session);
        mergerSessionStatusInit(request.getMergerId(), sid);
    }


    /**
     * 获取返回实体缓存
     *
     * @param sid 请求唯一标识
     * @return
     */
    public MatsResponse getResponse(String sid) {
        String mergerId = sidMergerMap.get(sid);
        if (StringUtils.isBlank(mergerId)) {
            return null;
        }
        MatsResponse response = responseCache.getIfPresent(mergerId);
        return response;
    }

    /**
     * 获取通道选择结果
     *
     * @param sid 请求唯一标识
     * @return
     */
    public MatsChannelSelectorVO getChannelSelectVO(String sid) {
        String mergerId = sidMergerMap.get(sid);
        return selectorVOCache.getIfPresent(mergerId);
    }


    /**
     * 通过sessionId刷新缓存
     *
     * @param sid 切片请求的唯一标识
     */
    public void refresh(String sid) {
        String mergerId = sidMergerMap.get(sid);
        sessionCache.getSession(mergerId);
        MatsResponse ifPresent = responseCache.getIfPresent(mergerId);
        if (null != ifPresent) {
            seqLockCache.getIfPresent(ifPresent.getSeq());
            asrCache.getIfPresent(ifPresent.getMergerId());
            monitorCache.getRecord(ifPresent.getSeq());
        }
    }

    /**
     * 通过sessionId移除缓存
     * @param mergerId  请求唯一标识
     * @param sessionId ws通道id
     */
    public void remove(String mergerId, String sessionId) {
        sessionCache.removeSession(mergerId);
        MatsResponse ifPresent = responseCache.getIfPresent(mergerId);
        if (null != ifPresent) {
            seqLockCache.invalidate(ifPresent.getSeq());
        }
        sessionCache.removeRequest(sessionId);
        responseCache.invalidate(mergerId);
        removeSid(mergerId);
    }

    /**
     * 缓存 asr 结果
     *
     * @param mergerId
     * @param timestamp
     * @param text
     */
    public void putAsrResponse(String mergerId, Long timestamp, String text) {
        log.info("缓存ASR结果, mergerId：{}, tiemstamp：{}, text：{}", mergerId, timestamp, text);
        ConcurrentHashMap<Long, String> ifPresent = asrCache.getIfPresent(mergerId);
        if (ifPresent == null) {
            ifPresent = new ConcurrentHashMap<>();
        }
        ifPresent.put(timestamp, text);
        asrCache.put(mergerId, ifPresent);
    }

    /**
     * 获取并且删除
     *
     * @param mergerId
     * @return
     */
    public String getAndRemoveAsrResponse(String mergerId) {
        ConcurrentHashMap<Long, String> ifPresent = asrCache.getIfPresent(mergerId);
        if (ifPresent == null) {
            return "";
        }
        ConcurrentHashMap.KeySetView<Long, String> keys = ifPresent.keySet();
        List<Long> keyList = keys.stream().sorted().collect(Collectors.toList());
        StringBuffer sb = new StringBuffer();
        for (Long key : keyList) {
            sb.append(ifPresent.get(key));
        }
        //删除缓存
        asrCache.invalidate(mergerId);
        return sb.toString();
    }

    public void removeSid(String mergerId) {
        Iterator<String> iterator = sidMergerMap.keySet().stream().iterator();
        while (iterator.hasNext()) {
            String next = iterator.next();
            String resText = sidMergerMap.get(next);
            if (StringUtils.equals(mergerId, resText)) {
                sidMergerMap.remove(next);
            }
        }
    }

    /**
     * 初始化每个 START -> DOING -> END 的生命周期
     *
     * @param mergerId
     * @param sid
     */
    public void mergerSessionStatusInit(String mergerId, String sid) {
        ConcurrentHashMap<String, Boolean> statusMap = sessionEndMap.get(mergerId);
        if (statusMap == null) {
            statusMap = new ConcurrentHashMap<>();
        }
        statusMap.put(sid, false);
        sessionEndMap.put(mergerId, statusMap);
    }

    /**
     * 结束每个 START -> DOING -> END 的声明周期
     * @param mergerId
     * @param sid
     */
    public void mergerSessionEnd(String mergerId, String sid) {
        ConcurrentHashMap<String, Boolean> statusMap = sessionEndMap.get(mergerId);
        if (statusMap == null) {
            throw new BusinessException(ResponseStatus.PRECONDITION_REQUIRED);
        }
        statusMap.put(sid, true);
        sessionEndMap.put(mergerId, statusMap);
    }

    /**
     * 是否整个合并周期的所有会话都已经完成
     * @param mergerId
     * @return
     */
    public boolean allIsEnd(String mergerId){
        ConcurrentHashMap<String, Boolean> statusMap = sessionEndMap.get(mergerId);
        if(statusMap == null){
            throw new BusinessException(ResponseStatus.PRECONDITION_REQUIRED);
        }
        Collection<Boolean> values = statusMap.values();
        for (Boolean value : values) {
            if(!value){
                return false;
            }
        }
        return true;
    }


}
