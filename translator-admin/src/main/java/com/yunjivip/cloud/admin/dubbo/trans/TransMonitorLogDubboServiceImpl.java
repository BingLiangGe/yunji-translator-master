package com.yunjivip.cloud.admin.dubbo.trans;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.trans.TransMonitorLog;
import com.yunjivip.cloud.admin.service.trans.TransMonitorLogService;
import com.yunjivip.cloud.dubbo.service.trans.TransMonitorLogDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/28
 */
@DubboService
public class TransMonitorLogDubboServiceImpl implements TransMonitorLogDubboService {

    @Autowired
    private TransMonitorLogService transMonitorLogService;

    @Override
    public void saveMonitorRecord(TransMonitorRecordVO recordVO) {
        if(recordVO==null){
            return;
        }
        TransMonitorLog transMonitorLog=new TransMonitorLog();
        transMonitorLog.setSeq(recordVO.getSeq());
        transMonitorLog.setAction(recordVO.getAction());
        transMonitorLog.setFromId(recordVO.getFromId());
        transMonitorLog.setToId(recordVO.getToId());
        transMonitorLog.setTag(recordVO.getTag());
        transMonitorLog.setChannels(recordVO.getChannels());
        transMonitorLog.setAsrResponse(recordVO.getAsrResponse());
        transMonitorLog.setAsrConsumeTime(recordVO.getAsrConsumeTime());
//        transMonitorLog.setTtResponse(recordVO.getTtResponse());
        transMonitorLog.setTtConsumeTime(recordVO.getTtConsumeTime());
        transMonitorLog.setTtsResponse(recordVO.getTtsResponse());
        transMonitorLog.setTtsConsumeTime(recordVO.getTtsConsumeTime());
        transMonitorLog.setMessage(recordVO.getMessage());
        transMonitorLog.setStatus(recordVO.getStatus());
        transMonitorLogService.save(transMonitorLog);
    }

    @Override
    public void updateTtResponse(String seq, String msg, Integer toId, long time, boolean isError) {
        transMonitorLogService.update(Wrappers.<TransMonitorLog>lambdaUpdate()
//                .set(!isError, TransMonitorLog::getTtResponse, msg)
                .set(isError, TransMonitorLog::getMessage, msg)
                .set(TransMonitorLog::getToId, toId)
                .set(TransMonitorLog::getStatus, isError ? -1 : 1)
                .eq(TransMonitorLog::getSeq, seq));
    }

}
