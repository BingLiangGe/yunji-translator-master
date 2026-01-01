package com.yunjivip.cloud.admin.mapper.sync;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.CloudDialogueTranslateTask;
import com.yunjivip.cloud.dubbo.vo.CloudDialogueTranslateTaskDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudSimultaneousInterpretationDelVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CloudDialogueTranslateTaskMapper extends BaseMapper<CloudDialogueTranslateTask> {
    /**
     * 修改同声传译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    int updateSyncId(@Param("syncId") Long syncId, @Param("id") Long id);

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudDialogueTranslateTaskDelVO> getListByUIdAndIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);

    /**
     * 查询要删除的网盘文件同步id集合
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<Long> getSyncIdsByIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);
}
