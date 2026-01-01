package com.yunjivip.cloud.admin.mapper.sync;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.CloudSimultaneousInterpretation;
import com.yunjivip.cloud.dubbo.vo.CloudSimultaneousInterpretationDelVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Description: 同声传译dao
 * @Author: PX
 * @Date: 2021/9/18 14:15
 */
@Mapper
@Repository
public interface CloudSimultaneousInterpretationMapper extends BaseMapper<CloudSimultaneousInterpretation> {
    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param delIdList
     * @return
     */
    List<CloudSimultaneousInterpretationDelVO> getListByUIdAndIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);

    /**
     * 修改同声传译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    int updateSyncId(@Param("syncId") Long syncId, @Param("id") Long id);

    /**
     * 查询要删除的网盘文件同步id集合
     * @param delIdList
     * @return
     */
    List<Long> getSyncIdsByIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);
}
