package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.user.CloudUser;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudUserService extends IService<CloudUser> {

    /**
     * 根据手机号码获取用户信息
     * @param phone
     * @return
     */
    CloudUser loadUserByPhone(String phone);
}
