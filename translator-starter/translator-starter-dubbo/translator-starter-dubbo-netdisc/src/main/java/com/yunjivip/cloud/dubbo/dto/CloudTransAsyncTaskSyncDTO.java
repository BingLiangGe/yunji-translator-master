package com.yunjivip.cloud.dubbo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

/**
 * 录音转写同步DTO
 * @author cyr
 * @date 2021/8/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudTransAsyncTaskSyncDTO implements Serializable {

    /**
     * 文件名
     */
    @NotBlank
    private String name;

    /**
     * 音频地址
     */
    @NotBlank
    private String fileUrl;

    /**
     * 切片文件地址
     */
    private String voiceUrl;

    /**
     * 源文件地址
     */
    private String xmlUrl;

    /**
     * 音频时长（秒）
     */
    @NotNull
    private Integer time;

    /**
     * 文件大小（byte）
     */
    @NotNull
    private Long fileSize;

    /**
     * 语言id
     */
    @NotNull
    private Long langId;

    /**
     * 客户端翻译记录ID
     */
    @NotBlank
    private String recordTransId;

    /**
     * 该文件创建时间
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
     * 该录音当前状态 转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成
     */
    private Integer status;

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

    /**
     * 录音转写子任务
     */
    private List<CloudTransAsyncSubTaskDTO> subTask;
}