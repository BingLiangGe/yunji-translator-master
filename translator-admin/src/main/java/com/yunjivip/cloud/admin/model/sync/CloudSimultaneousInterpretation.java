package com.yunjivip.cloud.admin.model.sync;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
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

/**
 * @Description: 云同声传译表
 * @Author: PX
 * @Date: 2021/9/18 14:16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "cloud_simultaneous_interpretation")
public class CloudSimultaneousInterpretation implements Serializable {
    @Id
    private Long id;
    /**
     * 文件名称
     */
    @TableField(value = "name")
    private String name;
    /**
     * 源语言ID
     */
    @TableField(value = "lang_id")
    private Long langId;
    /**
     * 目标语言ID
     */
    @TableField(value = "to_lang_id")
    private Long toLangId;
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
     * 文件大小byte
     */
    @TableField(value = "file_size")
    private Long fileSize;
    /**
     * 文件描述
     */
    @TableField(value = "file_desc")
    private String fileDesc;
    /**
     * 文件类型，1：文档，2：音频
     */
    @TableField(value = "file_type")
    private Integer fileType;
    /**
     * 同步时间
     */
    @TableField(value = "add_time")
    private LocalDateTime addTime;
    /**
     * 文件创建时间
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
     * 用户id
     */
    @TableField(value = "user_id")
    private String userId;
    /**
     * 客户端标识
     */
    @TableField(value = "identifier")
    private String identifier;
    /**
     * appid 来源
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
