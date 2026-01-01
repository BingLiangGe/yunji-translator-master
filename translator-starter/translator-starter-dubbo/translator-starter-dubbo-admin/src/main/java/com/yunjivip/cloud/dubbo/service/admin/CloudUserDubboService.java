package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.dubbo.po.user.CloudUserPO;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudUserDubboService {

    /**
     * 根据用户名查询用户信息
     * @param username
     * @return
     */
    CloudUserPO loadUserByUsername(String username,Long appId);

    /**
     * 根据手机号码查询用户信息
     * @param phone
     * @return
     */
    CloudUserPO loadUserByPhone(String phone,Long appId);

    /**
     * 刷新用户最新登录的ip/登录时间/登录次数
     * @param id
     * @param ip
     */
    void refreshUserLoginById(Long id,String ip);

    /**
     * 刷新用户登出时间
     * @param id
     */
    void refreshUserLogoutById(Long id);

    /**
     * 根据ID查询用户是否过期
     * @param userId
     * @return
     */
    boolean userIsExpireById(Long userId);

    /**
     * 根据用户名查询用户是否过期
     * @param username
     * @return
     */
    boolean userIsExpireByUsername(Long username);

    /**
     * 注册并绑定APP
     * @param phone
     * @param appId
     * @return
     */
    CloudUserPO registerUserByTag(String phone,Long appId);

    /**
     * 根据邮箱号码查询用户信息
     * @param email
     * @return
     */
//    CloudUserPO loadUserByEmail(String email);
}
