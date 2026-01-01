package com.yunjivip.cloud.admin.model.sync;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class CloudTransFileSync implements Serializable {

    @TableId(value = "id",type = IdType.INPUT)
    private Long id;

    /**
     * 所属模块：1 语音速记、2 录音转写、3 拍照翻译、4 对话翻译、5 文本翻译、6同声传译
     */
    @TableField(value = "model")
    private Integer model;

    /**
     * 文件名
     */
    @TableField(value = "name")
    private String name;

    /**
     * 文件URL
     */
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 文件格式
     */
    @TableField(value = "format")
    private String format;

    /**
     * 源语言ID
     */
    @TableField(value = "from_id")
    private Long fromId;

    /**
     * 目标语言ID
     */
    @TableField(value = "to_id")
    private Long toId;

    /**
     * 文件大小 /bit
     */
    @TableField(value = "file_size")
    private Long fileSize;

    /**
     * 文件类型，1：文档，2：音频
     */
    @TableField(value = "file_type")
    private Integer fileType;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Timestamp createTime;

    /**
     * 同步时间
     */
    @TableField(value = "add_time")
    private LocalDateTime addTime;

    /**
     * 用户ID
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * appId
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * App名称
     */
    @TableField(value = "app_name")
    private String appName;

    /**
     * 设备唯一标识
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 设备类型
     */
    @TableField(value = "device_type")
    private String deviceType;

    /**
     * 网盘文件同步表的id
     */
    @TableField(value = "sync_id")
    private Long syncId;

    /**
     * 备用参数字段
     */
    @TableField(value = "spare")
    private String spare;

    /**
     * 附加参数字段
     */
    @TableField(value = "attach")
    private String attach;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
