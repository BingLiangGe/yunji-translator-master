package com.yunjivip.cloud.starter.provider.google.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class GoogleTTRequest implements Serializable {
    /**
     * 文本内容
     */
    private final String text;

    /**
     * 目标语言code
     */
    private final String targetLanguageCode;

    /**
     * 秘钥
     */
    private final String key;

    /**
     * 地址
     */
    private final String host;
}
