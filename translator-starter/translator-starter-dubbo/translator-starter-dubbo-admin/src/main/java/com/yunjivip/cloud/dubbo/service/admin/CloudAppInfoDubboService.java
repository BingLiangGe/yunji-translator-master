package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.dubbo.dto.CloudAppInfoDTO;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudAppInfoDubboService {

    /**
     * 根据id查询 用户的app信息
     * @param appId
     * @return
     */
    CloudAppInfoPO loadUserAppInfoById(Long userId,Long appId);

    /**
     * 根据AppId查询 app信息
     * @param appId
     * @return
     */
    CloudAppInfoPO loadAppInfoById(Long appId);

    /**
     * 离线鉴权
     * @param appId
     * @return
     */
    CloudAppInfoPO cert(String appId);

    /**
     * 添加app用户
     *
     * @param cloudAppInfoDTO
     * @return
     */
    CloudAppInfoPO addAppInfo(CloudAppInfoDTO cloudAppInfoDTO);
}
