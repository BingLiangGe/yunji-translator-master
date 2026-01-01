package com.yunjivip.cloud.starter.provider.ibm.model;

import lombok.Data;

/**
 * @author snh
 * @description: TODO
 * @date 2021/11/8
 */
@Data
public class IBMProperty {

    public static final String ttHost = "https://api.kr-seo.language-translator.watson.cloud.ibm.com/instances/d0223f43-08fe-4ef4-9cf2-3ba95f542a0e";

    public static final String wsHost = "wss://api.kr-seo.speech-to-text.watson.cloud.ibm.com/instances/6802b6cc-1cb5-4421-83b6-3c5ad153f12c";

    public static final String ttsHost = "https://api.kr-seo.text-to-speech.watson.cloud.ibm.com/instances/1add4d95-62ef-4bf6-863b-2d666fded277";

    public static final String asrHost = "https://api.kr-seo.speech-to-text.watson.cloud.ibm.com/instances/6802b6cc-1cb5-4421-83b6-3c5ad153f12c";

    /**
     * IBM Watson tt翻译的时候版本控制使用的是 日期格式  YYYY-MM-DD
     */
    public static final String ttApiVersion = "2018-05-01";

    public static final String ttsApiVersion = "/v1/synthesize";

    public static final String asrApiVersion = "/v1/recognize";

    public static final String ttApiKey = "8NCykIcXJbcljKsCkIMXlWpZk3v0eaEZdl59IL7qh2mF";

    public static final String ttsApiKey = "jnwFnKO0UW6UW1gawWt4Y8NwIqMKKCs8VdkOcNLt5DSp";

    public static final String asrApiKey = "4oZq-pDc8ENTx1qBqgOza4U8eDWYOB4HKkfhbBdp08JA";

    public static final Integer corePoolSize = 20;

}
