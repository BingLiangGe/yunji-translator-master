package com.yunjivip.cloud.dubbo.service.record;

import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.dubbo.po.record.TtRecordDubboPO;
import com.yunjivip.cloud.dubbo.vo.record.TtRecordVO;

/**
 * tt翻译记录DB远程操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-26 11:41
 */
public interface TtRecordDubboService {

    Boolean insert(TtRecordDubboPO record);

    /**
     * 根据 Seq 查询翻译记录
     * @param seq
     * @param auth
     * @return
     */
    TtRecordVO getRecordBySeq(String seq, ApiAuthEntity auth);

    /**
     * 更新任务状态
     * @param sid
     * @param status
     * @param taskState
     * @param results
     * @return
     */
    Boolean updateTaskState(String sid,long time,Boolean status,Integer taskState,String results);
}
