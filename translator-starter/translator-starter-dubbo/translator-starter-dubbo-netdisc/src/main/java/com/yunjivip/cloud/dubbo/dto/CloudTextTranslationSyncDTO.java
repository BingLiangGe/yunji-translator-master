package com.yunjivip.cloud.dubbo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 同步云文本翻译
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudTextTranslationSyncDTO implements Serializable {
    /**
     * 文本翻译记录id
     */
    private Long id;

    /**
     * 文件名
     */
    @NotBlank
    private String name;

    /**
     * 源语言id
     */
    @NotNull
    private Long langId;

    /**
     * 文件大小byte
     */
    @NotNull
    private Long fileSize;

    /**
     * 文件URL
     */
    @NotBlank
    private String fileUrl;

    /**
     * 文件格式
     */
    @NotBlank
    private String format;

    /**
     * 目标语言ID
     */
    @NotNull
    private Long toLangId;

    /**
     * 目标语言文件大小 byte
     */
    @NotNull
    private Long toFileSize;

    /**
     * 目标语言文件URL
     */
    @NotBlank
    private String toFileUrl;

    /**
     * 创建时间
     */
    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Timestamp createTime;

    /**
     * 客户端本地时间
     */
    @NotBlank
    private String localTime;

    /**
     * 客户端标识
     */
    @NotBlank
    private String identifier;

    /**
     * 三方用户唯一标识
     */
    @NotBlank
    private String userId;

    /**
     * AppID
     */
    private Long appId;

    /**
     * App名称
     */
    private String appName;

    /**
     * 设备唯一标识
     */
    private String deviceTag;

    /**
     * 设备类型
     */
    private String deviceType;
    /**
     * 备用参数字段
     */
    private String spare;
    /**
     * 附加参数字段
     */
    private String attach;
}
