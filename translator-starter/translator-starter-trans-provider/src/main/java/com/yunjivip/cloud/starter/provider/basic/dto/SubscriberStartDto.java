package com.yunjivip.cloud.starter.provider.basic.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * ws 数据绑定
 *
 * @author: X-TAN
 * @date: 2024-09-02
 */
@Data
@Accessors(chain = true)
public class SubscriberStartDto {

    /**
     * 语言id
     */
    protected Integer langId;

    /**
     * ASR 语种
     */
    protected String languageCode;

    /**
     * 方言code
     */
    protected String dialectCode;

    /**
     * 每次发送给第三方的数据大小
     */
    protected Integer limitSendThirdAsrStreamSize;
    /**
     * 每次发送给三方的时间间隔
     */
    protected Integer limitSendThirdAsrStreamIntervalTime;

}
