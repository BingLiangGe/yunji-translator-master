package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.dubbo.po.user.CloudUserAccountPO;
import com.yunjivip.cloud.dubbo.po.user.CloudUserPO;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/8
 */
public interface CloudUserAccountDubboService {

    /**
     * 为用户开通指定 app 的账户
     * @param userPO
     * @return
     */
    boolean openAppAccount(CloudUserPO userPO,Long appId);

    /**
     * 为用户开通指定 app 的账户
     * @param userId
     * @param appId
     * @return
     */
    CloudUserAccountPO openAppAccount(Long userId, Long appId);

    /**
     * 获取用户指定APP的账户信息
     * @param userId
     * @param appId
     * @return
     */
    CloudUserAccountPO selectUserAppAccount(Long userId,Long appId);
}
