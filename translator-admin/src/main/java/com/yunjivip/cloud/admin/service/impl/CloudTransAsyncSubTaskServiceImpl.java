package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudTransAsyncSubTaskMapper;
import com.yunjivip.cloud.admin.model.sync.CloudTransAsyncSubTask;
import com.yunjivip.cloud.admin.service.CloudTransAsyncSubTaskService;
import com.yunjivip.cloud.dubbo.vo.CloudTransAsyncTaskDelVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author cyr
 * @date 2021/8/10
 */
@Service
public class CloudTransAsyncSubTaskServiceImpl extends ServiceImpl<CloudTransAsyncSubTaskMapper, CloudTransAsyncSubTask> implements CloudTransAsyncSubTaskService {
    /**
     * 根据上级任务记录id集合查询删除的信息
     * @param taskIdIdList
     * @return
     */
    @Override
    public List<CloudTransAsyncTaskDelVO> getSubTasksByTaskIds(List<Long> taskIdIdList) {
        return baseMapper.getListByTaskIds(taskIdIdList);
    }
}