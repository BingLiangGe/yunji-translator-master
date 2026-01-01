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
 * 录音转写子任务DTO
 * @author cyr
 * @date 2021/8/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudTransAsyncSubTaskDTO implements Serializable {
    /**
     * 文件地址
     */
    @NotBlank
    private String fileUrl;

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
     * 语言id
     */
    @NotNull
    private Long langId;

    /**
     * 是否为转写得到的源文本 0-false 1-true
     */
    @NotNull
    private Boolean isTransferTxt;

    /**
     * 源语言id
     */
    @NotNull
    private Long fromId;

    /**
     * 目标语言id
     */
    @NotNull
    private Long toId;

    /**
     * 客户端使用的标识
     */
    @NotBlank
    private String identifier;

    /**
     * 子任务转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成
     */
    @NotNull
    private Integer status;

    /**
     * 子任务创建时间
     */
    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Timestamp createTime;

    /**
     * 客户端本地时间
     */
    @NotBlank
    private String localTime;
}