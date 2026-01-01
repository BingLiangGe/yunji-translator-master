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
 * @date 2021/8/26
 */
@Builder
@Data
@TableName(value = "cloud_user_app")
public class CloudUserApp implements Serializable {

    @TableId(value = "id",type = IdType.INPUT)
    private Long id;

    @TableField(value = "user_id")
    private Long userId;

    @TableField(value = "app_id")
    private Long appId;
}
