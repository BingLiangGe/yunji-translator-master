package com.yunjivip.cloud.dubbo.vo.trans;

import lombok.Data;

import java.io.Serializable;

/**
 * 录音转写结果vo
 *
 * @author: zsl
 * @date: 2021-07-19
 */
@Data
public class AsyncTransferResultVO implements Serializable {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 地址
     */
    private String fileUrl;

    /**
     * 源文件
     */
    private String sourceFileUrl;

    /**
     * 失败原因
     */
    private String errorCode;
}
