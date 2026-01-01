package com.yunjivip.cloud.admin.mapper.sync;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.CloudTransAsyncSubTask;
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
public interface CloudTransAsyncSubTaskMapper extends BaseMapper<CloudTransAsyncSubTask> {
    /**
     * 根据上级任务记录id集合查询删除的信息
     * @param taskIdIdList
     * @return
     */
    List<CloudTransAsyncTaskDelVO> getListByTaskIds(@Param("taskIdIdList") List<Long> taskIdIdList);
}