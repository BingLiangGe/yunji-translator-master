package com.yunjivip.cloud.api.dto;

import lombok.Data;

/**
 * @author Bright
 * @description: TODO
 * @date 2022/9/13
 */
@Data
public class LimitTextTranslationDTO {

    /**
     * AppID
     */
    private Integer appId;

    /**
     * 签名
     */
    private String sign;

    /**
     * 需要翻译的文本
     */
    private String text;

    /**
     * 时间戳
     */
    private Long ts;
}
