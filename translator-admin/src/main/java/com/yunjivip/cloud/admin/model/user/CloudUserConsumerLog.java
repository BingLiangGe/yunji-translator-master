package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/24
 */
@Builder
@Data
@TableName(value = "cloud_user_consumer_log")
public class CloudUserConsumerLog implements Serializable {

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    @TableField(value = "user_id")
    private Long userId;

    @TableField(value = "func_id")
    private Long funcId;

    @TableField(value = "consumer_amount")
    private BigDecimal consumerAmount;

    @TableField(value = "consumer_status")
    private Integer consumerStatus;

    @TableField(value = "consumer_content")
    private String consumerContent;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "create_user")
    private String createUser;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    @TableField(value = "update_user")
    private String updateUser;

    @TableField(value = "delete_flag")
    private Integer deleteFlag;
}
