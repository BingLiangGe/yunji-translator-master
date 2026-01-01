package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.sync.CloudTransFileSync;
import com.yunjivip.cloud.dubbo.vo.CloudTransFileSyncDelVO;

import java.util.List;


/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudTransFileSyncService extends IService<CloudTransFileSync> {
    /**
     * 修改导出翻译文件同步表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    boolean updateSyncId(Long syncId, Long id);

    /**
     * 查询用户的模块同步记录是否存在
     * @param id
     * @param userId
     * @param appId
     * @return
     */
    Integer getModelById(Long id, String userId, Long appId);

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudTransFileSyncDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 查询要删除的网盘文件同步id集合
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<Long> getSyncIdsByIds(String userId, Long appId, List<Long> delIdList);
}
