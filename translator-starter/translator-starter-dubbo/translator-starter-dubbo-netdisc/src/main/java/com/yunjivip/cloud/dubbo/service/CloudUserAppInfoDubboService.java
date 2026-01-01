package com.yunjivip.cloud.dubbo.service;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/22 10:58
 */
public interface CloudUserAppInfoDubboService {
    // 校验appid是否存在
    boolean checkAppIdExist(Long appId);

    /**
     * 根据id查询app名称
     * @param appId
     * @return
     */
    String getAppNameById(Long appId);
}
