package com.yunjivip.cloud.ws.gateway.components.monitor;

import com.yunjivip.cloud.dubbo.service.trans.TransMonitorLogDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/28
 */
@Component
public class MonitorComponent {

    @DubboReference
    private TransMonitorLogDubboService transMonitorLogDubboService;

    @Autowired
    private MonitorCache monitorCache;

    @Async("saveRecordExecutor")
    public void saveMonitorRecord(TransMonitorRecordVO recordVO) {
        transMonitorLogDubboService.saveMonitorRecord(recordVO);
    }

    public void fail(String seq, String message) {
        TransMonitorRecordVO record = monitorCache.getRecord(seq);
        if(record!=null) {
            record.setStatus(-1);
            record.setMessage(message);
            saveMonitorRecord(record);
        }
    }
}
