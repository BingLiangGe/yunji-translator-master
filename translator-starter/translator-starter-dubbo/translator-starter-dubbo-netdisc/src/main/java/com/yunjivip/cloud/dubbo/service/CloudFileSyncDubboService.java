package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.CloudFileSyncPageDTO;
import com.yunjivip.cloud.dubbo.dto.UserCloudSyncsDTO;
import com.yunjivip.cloud.dubbo.vo.CloudFileSyncPageVO;
import com.yunjivip.cloud.dubbo.vo.UserCloudSyncInfoVO;

import java.util.List;

/**
 * @Description: 网盘文件同步服务
 * @Author: PX
 * @Date: 2021/9/24 16:40
 */
public interface CloudFileSyncDubboService {
    /**
     * 网盘首页列表展示查询用户各模块同步情况
     * @param userCloudSyncsDTO
     * @return
     */
    Response<UserCloudSyncInfoVO> getUserCloudSyncs(UserCloudSyncsDTO userCloudSyncsDTO);

    /**
     * 分页查询用户网盘文件同步记录列表
     * @param fileSyncPageDTO
     * @return
     */
    Response<PageVo<CloudFileSyncPageVO>> getPageList(CloudFileSyncPageDTO fileSyncPageDTO);
}
