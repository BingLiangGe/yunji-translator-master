package com.yunjivip.cloud.starter.provider.niu;

import lombok.Data;

/**
 * 小牛翻译传参
 */

@Data
public class NiuTtRequest {

    /**
     * 源语言code
     */
    private String sourcesLanguageCode;

    /**
     * 目标语言code
     */
    private String targetLanguageCode;

    /**
     * 地址
     */
    private String host;

    /**
     * 小牛apikey
     */
    private String apiKey;


    public static NiuTtRequest builder(String sourcesLanguageCode, String targetLanguageCode, String host, String apiKey) {
        NiuTtRequest request = new NiuTtRequest();
        request.setHost(host);
        request.setSourcesLanguageCode(sourcesLanguageCode);
        request.setTargetLanguageCode(targetLanguageCode);
        request.setApiKey(apiKey);
        return request;
    }

}
