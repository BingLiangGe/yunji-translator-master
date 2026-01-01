package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudTransAsyncTaskMapper;
import com.yunjivip.cloud.admin.model.sync.CloudTransAsyncTask;
import com.yunjivip.cloud.admin.service.CloudTransAsyncTaskService;
import com.yunjivip.cloud.dubbo.vo.CloudTransAsyncTaskDelVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author cyr
 * @date 2021/8/10
 */
@Service
public class CloudTransAsyncTaskServiceImpl extends ServiceImpl<CloudTransAsyncTaskMapper, CloudTransAsyncTask> implements CloudTransAsyncTaskService {
    /**
     * 修改同步录音转写表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSyncId(Long syncId, Long id) {
        CloudTransAsyncTask transAsyncTask = CloudTransAsyncTask.builder().id(id).syncId(syncId).updateTime(LocalDateTime.now()).build();
        return updateById(transAsyncTask);
    }

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudTransAsyncTaskDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return baseMapper.getListByUIdAndIds(userId, appId, delIdList);
    }

}