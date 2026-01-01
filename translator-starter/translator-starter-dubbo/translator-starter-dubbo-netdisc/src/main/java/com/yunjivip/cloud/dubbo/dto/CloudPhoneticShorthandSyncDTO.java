package com.yunjivip.cloud.dubbo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * @Description: 语音速记控同步
 * @Author: PX
 * @Date: 2021/9/25 10:22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudPhoneticShorthandSyncDTO implements Serializable {
    /**
     * 语音速记记录id
     */
    private Long id;

    /**
     * 语言id
     */
    @NotNull
    private Long langId;

    /**
     * 文件名
     */
    @NotBlank
    private String name;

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
     * 音频地址
     */
    private String voiceFileUrl;

    /**
     * 目标文件大小
     */
    private Long toFileSize;

    /**
     * 文件格式
     */
    @NotBlank
    private String format;

    /**
     * 文件描述
     */
    private String fileDesc;

    /**
     * 文件类型，1：文档，2：音频
     */
    @NotNull
    private Integer fileType;

    /**
     * 时长 秒
     */
    @NotNull
    private Integer time;

    /**
     * 同步时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime addTime;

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
     * 客户端标识
     */
    @NotBlank
    private String identifier;

    /**
     * 客户端本地时间
     */
    @NotBlank
    private String localTime;

    /**
     * 创建时间
     */
    @NotNull
    private Timestamp createTime;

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
