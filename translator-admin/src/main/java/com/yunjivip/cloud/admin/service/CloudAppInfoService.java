package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.user.CloudAppInfo;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.po.user.CloudUserAppPO;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudAppInfoService extends IService<CloudAppInfo> {

    /**
     * 根据用户Id跟appId查询 app的信息
     * @param userId
     * @param appId
     * @return
     */
    CloudAppInfoPO selectAppByUserIdAndAppId(Long userId, Long appId);

}
