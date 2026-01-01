package com.yunjivip.cloud.admin.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.sync.CloudTransAsyncSubTask;
import com.yunjivip.cloud.dubbo.vo.CloudTransAsyncTaskDelVO;

import java.util.List;

/**
 * 录音转写子任务
 *
 * @author cyr
 * @date 2021/8/10
 */
public interface CloudTransAsyncSubTaskService extends IService<CloudTransAsyncSubTask> {
    /**
     * 根据上级任务记录id集合查询删除的信息
     * @param taskIdIdList
     * @return
     */
    List<CloudTransAsyncTaskDelVO> getSubTasksByTaskIds(List<Long> taskIdIdList);
}