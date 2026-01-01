package com.yunjivip.cloud.admin.model.trans;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/29
 */
@Data
@TableName(value = "trans_log")
public class TransLog implements Serializable {

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    @TableField(value = "seq")
    private String seq;

    @TableField(value = "action")
    private String action;

    @TableField(value = "mode")
    private String mode;

    @TableField(value = "from")
    private Integer from;

    @TableField(value = "to")
    private Integer to;

    @TableField(value = "content")
    private String content;

    @TableField(value = "result")
    private String result;

    @TableField(value = "tag")
    private String tag;

    @TableField(value = "ip")
    private String ip;

    @TableField(value = "channel_code")
    private String channelCode;

    @TableField(value = "status")
    private boolean status;

    @TableField(value = "time")
    private long time;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

}
