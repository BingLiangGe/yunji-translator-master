package com.yunjivip.cloud.ws.gateway.components.cache;

import com.google.common.cache.*;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/28
 */
@Slf4j
@Component
public class MonitorCache implements RemovalListener<String,TransMonitorRecordVO> {


    private LoadingCache<String, TransMonitorRecordVO> cache = CacheBuilder.newBuilder()
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .maximumSize(Integer.MAX_VALUE)
            .removalListener(this::onRemoval)
            .build(new CacheLoader<String, TransMonitorRecordVO>() {
                @Override
                public TransMonitorRecordVO load(String key) throws Exception {
                    return null;
                }
            });


    public TransMonitorRecordVO getRecord(String seq) {
        TransMonitorRecordVO ifPresent = cache.getIfPresent(seq);
        return ifPresent;
    }

    public void put(String seq, TransMonitorRecordVO recordVO) {
        if (StringUtils.isNotBlank(seq)) {
            cache.put(seq, recordVO);
        }
    }

    public void remove(String seq) {
        cache.invalidate(seq);
    }

    @Override
    public void onRemoval(RemovalNotification<String, TransMonitorRecordVO> notification) {
        String key = notification.getKey();
        TransMonitorRecordVO value = notification.getValue();
        //log.info("操作日志 Monitor 缓存 Remove listener, seq：{}, data：{}",key,value);
    }
}
