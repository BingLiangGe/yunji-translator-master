package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/8
 */
@Data
@TableName(value = "cloud_user_account")
public class CloudUserAccount implements Serializable {

    @TableId(value = "id")
    private Long id;

    /**
     * 用户ID
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * appId
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * 可用余额
     */
    @TableField(value = "balance")
    private BigDecimal balance;

    /**
     * 冻结余额
     */
    @TableField(value = "freeze_balance")
    private BigDecimal freezeBalance;

    /**
     * 账户等级：1/2/3/4/5/6/7/8/9 目前最大支持9个等级
     */
    @TableField(value = "level")
    private Integer level;

    /**
     * 账户类型：预留字段
     */
    @TableField(value = "account_type")
    private Integer accountType;

    /**
     * 是否可用：0否 1是
     */
    @TableField(value = "enabled")
    private Boolean enabled;


    @Version
    @TableField("version")
    private Integer version;

    @TableField(value = "create_user", fill = FieldFill.INSERT)
    private String createUser;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_user", fill = FieldFill.INSERT_UPDATE)
    private String updateUser;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(value = "delete_flag")
    private Integer deleteFlag;

}
