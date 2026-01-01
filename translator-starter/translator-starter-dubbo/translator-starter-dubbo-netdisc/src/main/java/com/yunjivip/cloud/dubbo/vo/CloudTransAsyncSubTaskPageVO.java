package com.yunjivip.cloud.dubbo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 分页查询用户录音转写子任务列表
 */
@Data
public class CloudTransAsyncSubTaskPageVO implements Serializable {
    /**
     * 上级任务id
     */
    private Long taskId;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 文件名
     */
    private String name;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 语言id
     */
    private Long langId;

    /**
     * 是否为转写得到的源文本 0-false 1-true
     */
    private Boolean isTransferTxt;

    /**
     * 源语言id
     */
    private Long fromId;

    /**
     * 目标语言id
     */
    private Long toId;

    /**
     * 客户端使用的标识
     */
    private String identifier;

    /**
     * 子任务状态 转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成
     */
    private Integer status;

    /**
     * 同步时间
     */
    private LocalDateTime addTime;

    /**
     * 子任务创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Timestamp createTime;
}
