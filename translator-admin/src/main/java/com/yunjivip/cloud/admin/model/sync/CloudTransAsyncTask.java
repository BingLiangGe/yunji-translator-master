package com.yunjivip.cloud.admin.model.sync;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 录音转写实体类
 * @author cyr
 * @date 2021/8/10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("cloud_trans_async_task")
public class CloudTransAsyncTask implements Serializable {
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 文件名
     */
    @TableField(value = "name")
    private String name;

    /**
     * 音频地址
     */
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 切片音频地址
     */
    @TableField(value = "voice_url")
    private String voiceUrl;

    /**
     * 翻译源xml文件地址
     */
    @TableField(value = "xml_url")
    private String xmlUrl;

    /**
     * 音频时长（秒）
     */
    @TableField(value = "time")
    private Integer time;

    /**
     * 文件大小（byte）
     */
    @TableField(value = "file_size")
    private Long fileSize;

    /**
     * 文件类型，1：文档，2：音频
     */
    @TableField(value = "file_type")
    private Integer fileType;

    /**
     * 语言id
     */
    @TableField(value = "lang_id")
    private Long langId;

    /**
     * 客户端翻译记录ID
     */
    @TableField(value = "record_trans_id")
    private String recordTransId;

    /**
     * 同步时间
     */
    @TableField(value = "add_time")
    private LocalDateTime addTime;

    /**
     * 文件创建时间
     */
    @TableField(value = "create_time")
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
     * 用户唯一标识
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * appid 来源
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * 转写状态：-1:转写失败，1:创建成功，2:上传中，3:转写中，4:转写完成
     */
    @TableField(value = "status")
    private Integer status;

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