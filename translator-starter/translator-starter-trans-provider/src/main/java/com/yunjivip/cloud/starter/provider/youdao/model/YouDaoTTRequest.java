package com.yunjivip.cloud.starter.provider.youdao.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class YouDaoTTRequest implements Serializable {

    private final String appKey;

    private final String subscriptionKey;

    /**
     * 文本内容
     */
    private final String text;

    /**
     * 源语言code
     */
    private final String sourcesLanguageCode;

    /**
     * 目标语言code
     */
    private final String targetLanguageCode;

    /**
     * 地址
     */
    private final String host;


}
