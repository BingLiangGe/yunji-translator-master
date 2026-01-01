package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 拍照翻译同步
 * @author cyr
 * @date 2021/8/9
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudPhotoTransSyncDTO implements Serializable {

    /**
     * 文件名
     */
    @NotBlank
    private String name;

    /**
     * 语言id
     */
    @NotNull
    private Long langId;

    /**
     * 目标语言id
     */
    @NotNull
    private Long toLangId;

    /**
     * 文件大小（byte）
     */
    @NotNull
    private Long fileSize;

    /**
     * 音频地址
     */
    @NotBlank
    private String fileUrl;

    /**
     * xml文件地址
     */
    private String xmlUrl;

    /**
     * xml文件大小
     */
    private Long xmlSize;

    /**
     * 文件格式
     */
    @NotBlank
    private String format;

    /**
     * 创建时间
     */
    @NotNull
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