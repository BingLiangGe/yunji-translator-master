package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudTransFileSyncMapper;
import com.yunjivip.cloud.admin.model.sync.CloudTransFileSync;
import com.yunjivip.cloud.admin.service.CloudTransFileSyncService;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.dubbo.vo.CloudTransFileSyncDelVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Service
public class CloudTransFileSyncServiceImpl extends ServiceImpl<CloudTransFileSyncMapper, CloudTransFileSync> implements CloudTransFileSyncService {

    /**
     * 修改导出翻译文件同步表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSyncId(Long syncId, Long id) {
        CloudTransFileSync transFileSync = CloudTransFileSync.builder().id(id).syncId(syncId).updateTime(LocalDateTime.now()).build();
        return updateById(transFileSync);
    }

    /**
     * 查询用户的模块同步记录是否存在
     * @param id
     * @param userId
     * @param appId
     * @return
     */
    @Override
    public Integer getModelById(Long id, String userId, Long appId) {
        CloudTransFileSync transFileSync = baseMapper.selectOne(Wrappers.<CloudTransFileSync>lambdaQuery().eq(CloudTransFileSync::getId, id)
                .eq(CloudTransFileSync::getUserId, userId).eq(CloudTransFileSync::getAppId, appId));
        if(EmptyUtils.isEmpty(transFileSync)){
            return null;
        }
        return transFileSync.getModel();
    }

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudTransFileSyncDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return baseMapper.getListByUIdAndIds(userId, appId, delIdList);
    }

    /**
     * 查询要删除的网盘文件同步id集合
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<Long> getSyncIdsByIds(String userId, Long appId, List<Long> delIdList) {
        return baseMapper.getSyncIdsByIds(userId, appId, delIdList);
    }
}
