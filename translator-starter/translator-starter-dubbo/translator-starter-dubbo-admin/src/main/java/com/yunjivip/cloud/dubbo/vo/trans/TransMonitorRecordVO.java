package com.yunjivip.cloud.dubbo.vo.trans;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/28
 */
@Data
public class TransMonitorRecordVO implements Serializable {

    /**
     * 设备号
     */
    private String tag;

    /**
     * 请求唯一标识
     */
    private String seq;

    private String action;

    private Integer fromId;

    private Integer toId;

    private String channels;

    private String asrResponse;

    private Long asrConsumeTime;

    private String ttResponse;

    private Long ttConsumeTime;

    private String ttsResponse;

    private Long ttsConsumeTime;

    private Integer status;

    private String message;

}
