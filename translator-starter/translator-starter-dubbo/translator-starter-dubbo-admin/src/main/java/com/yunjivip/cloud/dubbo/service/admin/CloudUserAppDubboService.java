package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.dubbo.po.user.CloudUserAccountPO;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
public interface CloudUserAppDubboService {

    /**
     * 用户注册时绑定APP
     * @param userId
     * @param appId
     * @return
     */
    CloudUserAccountPO userBindApp(Long userId, Long appId);

}
