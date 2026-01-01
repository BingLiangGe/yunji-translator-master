package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudPhotoTransMapper;
import com.yunjivip.cloud.admin.model.sync.CloudPhotoTrans;
import com.yunjivip.cloud.admin.service.CloudPhotoTransService;
import com.yunjivip.cloud.dubbo.vo.CloudPhotoTransDelVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author cyr
 * @date 2021/8/9
 */
@Service
public class CloudPhotoTransServiceImpl extends ServiceImpl<CloudPhotoTransMapper, CloudPhotoTrans> implements CloudPhotoTransService {
    /**
     * 修改拍照翻译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSyncId(Long syncId, Long id) {
        CloudPhotoTrans photoTrans = CloudPhotoTrans.builder().id(id).syncId(syncId).updateTime(LocalDateTime.now()).build();
        return updateById(photoTrans);
    }

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudPhotoTransDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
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