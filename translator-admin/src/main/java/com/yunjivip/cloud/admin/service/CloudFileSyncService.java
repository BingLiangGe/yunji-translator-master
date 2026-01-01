package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.sync.CloudFileSync;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.dubbo.dto.CloudFileSyncAddDTO;
import com.yunjivip.cloud.dubbo.dto.CloudFileSyncPageDTO;
import com.yunjivip.cloud.dubbo.dto.UserCloudSyncsDTO;
import com.yunjivip.cloud.dubbo.vo.CloudFileSyncPageVO;

import java.util.List;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/24 16:42
 */
public interface CloudFileSyncService extends IService<CloudFileSync> {
    /**
     * 保存网盘文件同步记录
     * @param fileSyncAddDTO
     * @return
     */
    boolean saveSyncRecord(CloudFileSyncAddDTO fileSyncAddDTO);

    /**
     * 批量删除网盘文件同步表的记录
     * @param syncIdList
     * @return
     */
    boolean batchRemoveList(List<Long> syncIdList);

    /**
     * 根据model获取用户各模块同步记录数量
     * @param userCloudSyncsDTO
     * @param model
     * @return
     */
    Long getSyncCountByModel(UserCloudSyncsDTO userCloudSyncsDTO, Integer model);

    /**
     * 根据type操作类型获取用户同步记录数量
     * @param userCloudSyncsDTO
     * @param type
     * @return
     */
    Long getExportSyncCount(UserCloudSyncsDTO userCloudSyncsDTO, Integer type);

    /**
     * 分页查询用户网盘文件同步记录列表
     * @param fileSyncPageDTO
     * @return
     */
    PageVo<CloudFileSyncPageVO> getPageList(CloudFileSyncPageDTO fileSyncPageDTO);
}
