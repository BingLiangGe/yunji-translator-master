package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/24
 */
@Builder
@Data
@TableName(value = "cloud_user")
public class CloudUser implements Serializable {

    @TableId(value = "id")
    private Long id;

    /**
     * 用户名
     */
    @TableField(value = "username")
    private String username;

    /**
     * 密码
     */
    @TableField(value = "password")
    private String password;

    /**
     * 手机号码
     */
    @TableField(value = "phone")
    private String phone;

    /**
     * 邮箱
     */
    @TableField(value = "email")
    public String email;

    /**
     * 注册通道
     */
    @TableField(value = "channel")
    public Integer channel;

    /**
     * 用户状态：0不可用 1可用
     */
    @TableField(value = "enabled")
    public Integer enabled;

    /**
     * 用户类型：1普通用户   2接入商户  3免费用户（内部使用）
     */
    @TableField(value = "type")
    private Integer type;

    /**
     * 生日
     */
    @TableField(value = "birthday")
    private LocalDate birthday;

    /**
     * 性别
     */
    @TableField(value = "gender")
    private Integer gender;

    /**
     * 头像URL
     */
    @TableField(value = "avatar_url")
    private String avatarUrl;

    /**
     * 微信OpenId
     */
    @TableField(value = "wechat_id")
    private String wechatId;

    /**
     * 微信昵称
     */
    @TableField(value = "wechat_nickname")
    private String wechatNickname;

    /**
     * 微博OpenId
     */
    @TableField(value = "weibo_id")
    private String weiboId;

    /**
     * 抖音OpenId
     */
    @TableField(value = "tiktok_id")
    private String tiktokId;

    /**
     * QQ OpenId
     */
    @TableField(value = "qq_id")
    private String qqId;

    /**
     * 最后一次登陆时间
     */
    @TableField(value = "last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 最后一次登出时间
     */
    @TableField(value = "last_logout_time")
    private LocalDateTime lastLogoutTime;

    /**
     * 最后一次登陆IP
     */
    @TableField(value = "last_login_ip")
    private String lastLoginIp;

    /**
     * 登陆次数
     */
    @TableField(value = "login_count")
    private Integer loginCount;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    @TableField(value = "create_user")
    private String createUser;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 更新人
     */
    @TableField(value = "update_user")
    private String updateUser;

    /**
     * 软删除标记
     */
    @TableField(value = "delete_flag")
    private Integer deleteFlag;
}

