package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudDialogueTranslateTaskMapper;
import com.yunjivip.cloud.admin.model.sync.CloudDialogueTranslateTask;
import com.yunjivip.cloud.admin.service.CloudDialogueTranslateTaskService;
import com.yunjivip.cloud.dubbo.vo.CloudDialogueTranslateTaskDelVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 云对话翻译服务实现
 */
@Service
public class CloudDialogueTranslateTaskServiceImpl extends ServiceImpl<CloudDialogueTranslateTaskMapper, CloudDialogueTranslateTask> implements CloudDialogueTranslateTaskService {

    /**
     * 修改同声传译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSyncId(Long syncId, Long id) {
        CloudDialogueTranslateTask dialogueTranslateTask = CloudDialogueTranslateTask.builder().id(id)
                .syncId(syncId).updateTime(LocalDateTime.now()).build();
        return updateById(dialogueTranslateTask);
    }

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudDialogueTranslateTaskDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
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
