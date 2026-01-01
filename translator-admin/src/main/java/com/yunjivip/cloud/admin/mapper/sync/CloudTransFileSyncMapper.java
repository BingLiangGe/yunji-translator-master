package com.yunjivip.cloud.admin.mapper.sync;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.CloudTransFileSync;
import com.yunjivip.cloud.dubbo.vo.CloudTransFileSyncDelVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Mapper
@Repository
public interface CloudTransFileSyncMapper extends BaseMapper<CloudTransFileSync> {
    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudTransFileSyncDelVO> getListByUIdAndIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);

    /**
     * 查询要删除的网盘文件同步id集合
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<Long> getSyncIdsByIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);
}
