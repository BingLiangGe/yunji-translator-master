package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunjivip.cloud.starter.mybatis.base.BaseEntity;
import lombok.Data;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/8
 */
@Data
@TableName(value = "sys_user_role")
public class SysUserRole extends BaseEntity {

    @TableField(value = "user_id")
    private Long userId;

    @TableField(value = "account_id")
    private Long accountId;

    @TableField(value = "role_id")
    private Long roleId;

    @TableField(value = "expire_time")
    private long expireTime;

    @TableField(value = "enabled")
    private Integer enabled;

}
