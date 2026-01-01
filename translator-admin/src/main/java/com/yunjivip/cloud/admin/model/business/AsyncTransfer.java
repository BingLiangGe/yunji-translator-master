package com.yunjivip.cloud.admin.model.business;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yunjivip.cloud.core.enums.AsyncTransferTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 录音转写service
 *
 * @author: zsl
 * @date: 2021-07-19
 */
@Data
@TableName("trans_async")
public class AsyncTransfer extends Model<AsyncTransfer> {

    /**
     * 订单号
     */
    @TableId(type = IdType.INPUT)
    private String orderNo;

    @TableField("file_name")
    private String fileName;

    /**
     * 源文件地址
     */
    @TableField("file_url")
    private String fileUrl;

    /**
     * 录音转写源文件后文件地址
     */
    @TableField("source_file_url")
    private String sourceFileUrl;

    /**
     * 翻译后文件地址
     */
    @TableField("trans_file_url")
    private String transFileUrl;

    /**
     * 源语言id
     */
    @TableField("from_id")
    private Integer fromId;

    /**
     * 目标语言id
     */
    @TableField("to_id")
    private Integer toId;

    /**
     * 翻译类型 0：音频 1：文本
     * @see AsyncTransferTypeEnum
     */
    @TableField("trans_type")
    private Integer transType;

    /**
     * 状态-1-转写失败，0-转写中，1-转写完成
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

    /**
     * 创建人
     */
    @TableField("create_user")
    private String createUser;

    /**
     * 应用id
     */
    @TableField("app_id")
    private String appId;

    /**
     * 失败原因
     */
    @TableField("msg")
    private String msg;
}
