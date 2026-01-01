package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.dubbo.vo.admin.AdminTokenVo;

/**
 * AdminDubboService 管理员dubbo服务
 * <p>
 * Created by mike on 2024/11/10
 */
public interface AdminDubboService {

    /**
     * 创建令牌
     */
    AdminTokenVo createToken(Long appId, String username, String password);

    /**
     * 令牌信息
     */
    AdminTokenVo tokenInfo(String token) throws BusinessException;

    /**
     * 登出
     */
    void logout(String token) throws BusinessException;
}
