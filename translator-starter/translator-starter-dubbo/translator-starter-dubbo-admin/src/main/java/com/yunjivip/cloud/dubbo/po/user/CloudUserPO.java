package com.yunjivip.cloud.dubbo.po.user;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Builder
@Data
public class CloudUserPO implements Serializable {

    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 邮箱
     */
    public String email;

    /**
     * 注册通道
     */
    public Integer channel;

    /**
     * 用户状态：0不可用 1可用
     */
    public Integer enabled;

    /**
     * 用户类型：1普通用户   2接入商户  3免费用户（内部使用）
     */
    private Integer type;

    /**
     * 用户当前登录APP对应账户的信息
     */
    private CloudUserAccountPO userAccountPO;

    /**
     * 最后一次登陆时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 最后一次登出时间
     */
    private LocalDateTime lastLogoutTime;

    /**
     * 最后一次登陆IP
     */
    private String lastLoginIp;

    /**
     * 登陆次数
     */
    private Integer loginCount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    private String createUser;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 更新人
     */
    private String updateUser;
}
