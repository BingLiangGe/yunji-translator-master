package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.sync.CloudPhoneticShorthand;
import com.yunjivip.cloud.dubbo.vo.CloudPhoneticShorthandDelVO;

import java.util.List;


public interface CloudPhoneticShorthandService extends IService<CloudPhoneticShorthand> {
    /**
     * 修改语音速记表中的网盘同步记录id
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
    List<CloudPhoneticShorthandDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 查询要删除的网盘文件同步id集合
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<Long> getSyncIdsByIds(String userId, Long appId, List<Long> delIdList);
}
