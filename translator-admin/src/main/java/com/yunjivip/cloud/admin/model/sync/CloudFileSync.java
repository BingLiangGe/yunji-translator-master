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

/**
 * @Description: 网盘文件同步表
 * @Author: PX
 * @Date: 2021/9/24 16:44
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "cloud_file_sync")
public class CloudFileSync implements Serializable {
    /**
     * 网盘文件同步记录id
     */
    @Id
    private Long id;
    /**
     * 模块类型：1语音速记、2录音转写、3拍照翻译、4对话翻译、5文本翻译、6同声传译
     */
    @TableField(value = "model")
    private Integer model;
    /**
     * 操作类型：1功能，2导出同步
     */
    @TableField(value = "type")
    private Integer type;
    /**
     * 文件名称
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
    @TableField(value = "from_lang_id")
    private Long fromLangId;
    /**
     * 目标语言ID
     */
    @TableField(value = "to_lang_id")
    private Long toLangId;
    /**
     * 文件大小byte
     */
    @TableField(value = "file_size")
    private Long fileSize;
    /**
     * 文件类型，1：文档，2：音频
     */
    @TableField(value = "file_type")
    private Integer fileType;
    /**
     * 时长 秒
     */
    @TableField(value = "time")
    private Integer time;
    /**
     * xml文件地址
     */
    @TableField(value = "xml_url")
    private String xmlUrl;
    /**
     * xml文件大小byte
     */
    @TableField(value = "xml_size")
    private Long xmlSize;
    /**
     * 目标文件地址
     */
    @TableField(value = "to_file_url")
    private String toFileUrl;
    /**
     * 目标文件大小：byte
     */
    @TableField(value = "to_file_size")
    private Long toFileSize;
    /**
     * 文件创建时间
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
     * 同步时间的月份
     */
    @TableField(value = "month")
    private String month;
    /**
     * 上级任务id(录音转写)
     */
    @TableField(value = "parent_task_id")
    private Long parentTaskId;
    /**
     * 切片文件地址
     */
    @TableField(value = "voice_url")
    private String voiceUrl;
    /**
     * 客户端翻译记录ID
     */
    @TableField(value = "record_trans_id")
    private String recordTransId;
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
     * 转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成
     */
    @TableField(value = "status")
    private Integer status;
    /**
     * 子任务语言id(录音转写)
     */
    @TableField(value = "lang_id")
    private Long langId;
}
