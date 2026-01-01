package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/24
 */
@Builder
@Data
@TableName(value = "cloud_app_function")
public class CloudAppFunction implements Serializable {

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
     * 应用ID
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * 功能ID
     */
    @TableField(value = "func_id")
    private Long funcId;

    /**
     * 是否开启：0未开启  1开启
     */
    @TableField(value = "enabled")
    private Integer enabled;

}
