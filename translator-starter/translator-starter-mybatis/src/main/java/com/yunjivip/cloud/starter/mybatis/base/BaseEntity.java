package com.yunjivip.cloud.starter.mybatis.base;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO 数据库实体基类
 * @date 2021/9/13
 */
@Data
public class BaseEntity implements Serializable {

    @TableId(value = "id",type = IdType.ID_WORKER)
    private Long id;

    @Version
    private Integer version;

    @TableField(value = "create_user",fill = FieldFill.INSERT)
    private String createUser;

    @TableField(value = "create_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime createTime;

    @TableField(value = "update_user",fill = FieldFill.INSERT_UPDATE)
    private String updateUser;

    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime=LocalDateTime.now();

    @TableField(value = "delete_flag",fill = FieldFill.INSERT)
    private Integer deleteFlag;
}
