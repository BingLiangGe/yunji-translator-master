package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.sync.CloudSimultaneousInterpretation;
import com.yunjivip.cloud.dubbo.vo.CloudSimultaneousInterpretationDelVO;

import java.util.List;

/**
 * @Description: 同声传译
 * @Author: PX
 * @Date: 2021/9/18 14:12
 */
public interface CloudSimultaneousInterpretationService extends IService<CloudSimultaneousInterpretation> {
    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudSimultaneousInterpretationDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 修改同声传译表中的网盘同步记录id
     * @param id
     * @param syncId
     * @return
     */
    boolean updateSyncId(Long syncId, Long id);

    /**
     * 查询要删除的网盘文件同步id集合
     * @param delIdList
     * @return
     */
    List<Long> getSyncIdsByIds(String userId, Long appId, List<Long> delIdList);
}
