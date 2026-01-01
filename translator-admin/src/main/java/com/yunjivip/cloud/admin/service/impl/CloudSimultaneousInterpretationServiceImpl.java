package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudSimultaneousInterpretationMapper;
import com.yunjivip.cloud.admin.model.sync.CloudSimultaneousInterpretation;
import com.yunjivip.cloud.admin.service.CloudSimultaneousInterpretationService;
import com.yunjivip.cloud.dubbo.vo.CloudSimultaneousInterpretationDelVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description: 同声传译
 * @Author: PX
 * @Date: 2021/9/18 14:13
 */
@Service
public class CloudSimultaneousInterpretationServiceImpl extends ServiceImpl<CloudSimultaneousInterpretationMapper, CloudSimultaneousInterpretation> implements CloudSimultaneousInterpretationService {
    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudSimultaneousInterpretationDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return baseMapper.getListByUIdAndIds(userId, appId, delIdList);
    }

    /**
     * 修改同声传译表中的网盘同步记录id
     * @param id
     * @param syncId
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSyncId(Long syncId, Long id) {
        CloudSimultaneousInterpretation simultaneousInterpretation = CloudSimultaneousInterpretation.builder().id(id)
                .syncId(syncId).updateTime(LocalDateTime.now()).build();
        return updateById(simultaneousInterpretation);
    }

    /**
     * 查询要删除的网盘文件同步id集合
     * @param delIdList
     * @return
     */
    @Override
    public List<Long> getSyncIdsByIds(String userId, Long appId, List<Long> delIdList) {
        return baseMapper.getSyncIdsByIds(userId, appId, delIdList);
    }
}
