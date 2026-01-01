package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.dto.SimpleAppInfoDTO;
import com.yunjivip.cloud.admin.model.user.CloudAppInfo;

import java.util.List;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/22 11:14
 */
public interface CloudUserAppInfoService extends IService<CloudAppInfo> {
    /**
     * 根据id查询app名称
     * @param appId
     * @return
     */
    String getAppNameById(Long appId);


    /**
     * 查询所有有效 App 的 简要信息（id + 名称）
     */
    List<SimpleAppInfoDTO> listSimpleApps();
}
