package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.sync.CloudTransAsyncTask;
import com.yunjivip.cloud.dubbo.vo.CloudTransAsyncTaskDelVO;

import java.util.List;


/**
 * 录音转写服务
 *
 * @author cyr
 * @date 2021/8/10
 */
public interface CloudTransAsyncTaskService extends IService<CloudTransAsyncTask> {
    /**
     * 修改同步录音转写表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    boolean updateSyncId(Long syncId, Long id);

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudTransAsyncTaskDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);
}