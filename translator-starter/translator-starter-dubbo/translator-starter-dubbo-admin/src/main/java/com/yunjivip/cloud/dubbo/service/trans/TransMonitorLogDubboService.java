package com.yunjivip.cloud.dubbo.service.trans;

import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/28
 */
public interface TransMonitorLogDubboService {

    void saveMonitorRecord(TransMonitorRecordVO recordVO);

    /**
     * 更新TT响应数据
     * @param seq
     * @param msg
     * @param time
     * @param isError
     */
    void updateTtResponse(String seq, String msg,Integer toId, long time, boolean isError);
}
