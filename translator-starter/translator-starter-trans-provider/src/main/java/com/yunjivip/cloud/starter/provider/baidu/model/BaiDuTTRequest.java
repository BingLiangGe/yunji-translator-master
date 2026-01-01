package com.yunjivip.cloud.starter.provider.baidu.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class BaiDuTTRequest implements Serializable {
    /**
     * 账号
     */
    private final String appId;

    /**
     * 秘钥
     */
    private final String securityKey;

    /**
     * 文本内容
     */
    private final String text;

    /**
     * 源语言
     */
    private final String sourcesLanguageCode;

    /**
     * 目标语言
     */
    private final String targetLanguageCode;

    /**
     * 地址
     */
    private final String host;
}
