package com.yunjivip.cloud.api.dto;

import lombok.Data;

import java.io.Serializable;


/**
 * 录音转写创建任务dto
 *
 * @author: zsl
 * @date: 2021-07-19
 */
@Data
public class AsyncTransferCreateDTO implements Serializable {

    /**
     * asr的格式
     */
    private String asrFormat;

    /**
     * 源语言id
     */
    private Integer fromId;

    /**
     * 目标语言id
     */
    private Integer toId;

    /**
     * 文件地址
     */
    private String ossUrl;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件夹
     */
    private String folder;
    /**
     * 用户id
     */
    private String userId;
}
