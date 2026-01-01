package com.yunjivip.cloud.admin.mapper.sync;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.CloudFileSync;
import com.yunjivip.cloud.dubbo.dto.CloudFileSyncPageDTO;
import com.yunjivip.cloud.dubbo.dto.UserCloudSyncsDTO;
import com.yunjivip.cloud.dubbo.vo.CloudFileSyncPageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/24 16:43
 */
@Mapper
@Repository
public interface CloudFileSyncMapper extends BaseMapper<CloudFileSync> {
    /**
     * 根据model获取用户各模块同步记录数量
     * @param model
     * @param userCloudSyncsDTO
     * @return
     */
    Long getSyncCountByModel(@Param("model") Integer model, @Param("dto") UserCloudSyncsDTO userCloudSyncsDTO);

    /**
     * 根据type操作类型获取用户同步记录数量
     * @param type
     * @param userCloudSyncsDTO
     * @return
     */
    Long getSyncCountByType(@Param("type") Integer type, @Param("dto") UserCloudSyncsDTO userCloudSyncsDTO);

    /**
     * 分页查询用户网盘文件同步记录列表
     * @param fileSyncPageDTO
     * @return
     */
    List<CloudFileSyncPageVO> getPageSyncList(CloudFileSyncPageDTO fileSyncPageDTO);

    /**
     * 查询用户网盘文件同步记录列表总数
     * @param fileSyncPageDTO
     * @return
     */
    Long getSyncListCount(CloudFileSyncPageDTO fileSyncPageDTO);
}
