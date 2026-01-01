package com.yunjivip.cloud.admin.mapper.sync;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.CloudTransAsyncTask;
import com.yunjivip.cloud.dubbo.vo.CloudTransAsyncTaskDelVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author cyr
 * @date 2021/8/10
 */
@Mapper
@Repository
public interface CloudTransAsyncTaskMapper extends BaseMapper<CloudTransAsyncTask> {
    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudTransAsyncTaskDelVO> getListByUIdAndIds(@Param("userId") String userId, @Param("appId") Long appId, @Param("delIdList") List<Long> delIdList);
}