package com.yunjivip.cloud.admin.model.sync;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "cloud_phonetic_shorthand")
public class CloudPhoneticShorthand implements Serializable {
    /**
     * 记录id
     */
    @Id
    private Long id;

    /**
     * 语言id
     */
    @TableField(value = "lang_id")
    private Long langId;

    /**
     * 文件名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 文件大小
     */
    @TableField(value = "file_size")
    private Long fileSize;

    /**
     * 目标文件大小（byte）
     */
    @TableField(value = "to_file_size")
    private Long toFileSize;

    /**
     * 文件地址
     */
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 音频地址
     */
    @TableField(value = "voice_file_url")
    private String voiceFileUrl;

    /**
     * 音频地址
     */
    @TableField(value = "file_desc")
    private String fileDesc;

    /**
     * 文件格式
     */
    @TableField(value = "format")
    private String format;

    /**
     * 文件类型，1：文档，2：音频
     */
    @TableField(value = "file_type")
    private Integer fileType;

    /**
     * 时长
     */
    @TableField(value = "time")
    private Integer time;

    /**
     * 同步时间
     */
    @TableField(value = "add_time")
    private LocalDateTime addTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Timestamp createTime;

    /**
     * 客户端本地时间
     */
    @TableField(value = "local_time")
    private String localTime;

    /**
     * 客户端标识
     */
    @TableField(value = "identifier")
    private String identifier;

    /**
     * 用户ID
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * appid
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
