package com.yunjivip.cloud.dubbo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.sql.Timestamp;

/**
 * @author snh
 * @description: TODO 所有模块翻译文件同步DTO
 * @date 2021/8/25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudTransFileSyncDTO implements Serializable {

    /**
     * 所属模块 1 语音速记、2录音转写、3拍照翻译、4对话翻译、5 文本翻译、6同声传译
     */
    @NotNull
    private Integer model;

    /**
     * 文件名
     */
    @NotBlank
    private String name;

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
     * 源语言ID
     */
    @NotNull
    private Long fromId;

    /**
     * 目标语言ID
     */
    private Long toId;

    /**
     * 文件大小：byte
     */
    @NotNull
    private Long fileSize;

    /**
     * 文件类型，1：文档，2：音频
     */
    @NotNull
    private Integer fileType;

    /**
     * 创建时间
     */
    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Timestamp createTime;

    /**
     * 用户ID
     */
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

