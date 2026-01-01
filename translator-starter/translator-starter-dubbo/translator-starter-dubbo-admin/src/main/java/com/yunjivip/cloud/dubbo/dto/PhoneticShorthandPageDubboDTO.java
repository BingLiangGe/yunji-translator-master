package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 语音速记
 *
 * @author: X-TAN
 * @date: 2021-06-29 18:26
 */
@Data
public class PhoneticShorthandPageDubboDTO implements Serializable {

    /**
     * 页码
     */
    private Long pageNum;

    /**
     * 页大小
     */
    private Long pageSize;

    /**
     * app业务id
     */
    private String appBizId;

    /**
     * 唯一标识（设备号/手机号/用户id）
     */
    private String tag;

    /**
     * 是否根据创建时间倒排
     */
    private Boolean orderByCreateTimeDesc;

    /**
     * 是否根据音频时长倒排
     */
    private Boolean orderByVoiceTimeDesc;

}
