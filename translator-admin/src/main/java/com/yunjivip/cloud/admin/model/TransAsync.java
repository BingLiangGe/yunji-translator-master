package com.yunjivip.cloud.admin.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author John
 * @since 2021/9/27 15:08
 */
@Data
@TableName(value = "trans_async")
public class TransAsync implements Serializable {

    @TableField(value = "order_no")
    private String orderNo;

    @TableField(value = "file_url")
    private String fileUrl;

    @TableField(value = "trans_file_url")
    private String transFileUrl;

    @TableField(value = "from_id")
    private Integer fromId;

    @TableField(value = "to_id")
    private Integer toId;

    @TableField(value = "trans_type")
    private Integer transType;

    @TableField(value = "status")
    private Integer status;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time")
    private LocalDateTime  updateTime;

    @TableField(value = "source_file_url")
    private String sourceFileUrl;

    @TableField(value = "msg")
    private String msg;

    @TableField(value = "create_user")
    private String createUser;

    @TableField(value = "app_id")
    private String appId;
}
