package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * @author cyr
 * @date 2021/8/10
 */
@Data
public class CloudTransAsyncTaskInfoVO implements Serializable {
    /**
     * id
     */
    private String id;

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 文件大小
     */
    private Integer fileSize;

    /**
     * 语言id
     */
    private Integer langId;

    /**
     * 文件名
     */
    private String name;

    private String identifier;

    /**
     * 是否为转写得到的源文本 0-false 1-true
     */
    private Boolean isTransferTxt;

    /**
     * 同步时间
     */
    private LocalDateTime addTime;

    /**
     * 	文件创建时间
     */
    private Timestamp createTime;

    /**
     * 转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成
     */
    private Integer status;
}