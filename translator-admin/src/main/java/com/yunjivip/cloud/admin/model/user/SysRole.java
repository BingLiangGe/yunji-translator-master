package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunjivip.cloud.starter.mybatis.base.BaseEntity;
import lombok.Data;

/**
 * @author snh
 * @description: TODO 系统角色
 * @date 2021/10/8
 */
@Data
@TableName(value = "sys_role")
public class SysRole extends BaseEntity {

    /**
     * 角色名
     */
    @TableField(value = "role_name")
    private String roleName;

    /**
     * 角色代码
     */
    @TableField(value = "role_code")
    private String roleCode;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 扩展字段
     */
    @TableField(value = "extend")
    private String extend;

}
