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

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 云对话翻译表
 */
@Builder
@Data
@TableName(value = "cloud_dialogue_translate_task")
@NoArgsConstructor
@AllArgsConstructor
public class CloudDialogueTranslateTask extends Model<CloudDialogueTranslateTask> {

    @Id
    private Long id;

    @TableField(value = "name")
    private String name;

    @TableField(value = "lang_id")
    private Long langId;

    @TableField(value = "to_lang_id")
    private Long toLangId;

    @TableField(value = "file_url")
    private String fileUrl;

    @TableField(value = "format")
    private String format;

    @TableField(value = "file_size")
    private Long fileSize;

    @TableField(value = "file_desc")
    private String fileDesc;
    /**
     * 文件类型，1：文档，2：音频
     */
    @TableField(value = "file_type")
    private Integer fileType;

    @TableField(value = "add_time")
    private LocalDateTime addTime;

    @TableField(value = "create_time")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Timestamp createTime;

    @TableField(value = "user_id")
    private String userId;

    @TableField(value = "app_id")
    private Long appId;

    @TableField(value = "identifier")
    private String identifier;

    @TableField(value = "local_time")
    private String localTime;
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
