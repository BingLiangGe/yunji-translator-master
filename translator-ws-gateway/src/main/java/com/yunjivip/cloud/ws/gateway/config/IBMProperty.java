package com.yunjivip.cloud.ws.gateway.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author snh
 * @description: TODO
 * @date 2021/11/8
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ibm")
public class IBMProperty {


    @Value("https://api.kr-seo.language-translator.watson.cloud.ibm.com/instances/d0223f43-08fe-4ef4-9cf2-3ba95f542a0e")
    public String ttHost;

    @Value("wss://api.kr-seo.speech-to-text.watson.cloud.ibm.com/instances/6802b6cc-1cb5-4421-83b6-3c5ad153f12c")
    public String wsHost;

    @Value("https://api.kr-seo.text-to-speech.watson.cloud.ibm.com/instances/1add4d95-62ef-4bf6-863b-2d666fded277")
    public String ttsHost;

    @Value("https://api.kr-seo.speech-to-text.watson.cloud.ibm.com/instances/6802b6cc-1cb5-4421-83b6-3c5ad153f12c")
    public String asrHost;

    /**
     *  IBM Watson tt翻译的时候版本控制使用的是 日期格式  YYYY-MM-DD
     */
    @Value("2018-05-01")
    public String ttApiVersion;

    @Value("/v1/synthesize")
    public String ttsApiVersion;

    @Value("/v1/recognize")
    public String asrApiVersion;

    @Value("8NCykIcXJbcljKsCkIMXlWpZk3v0eaEZdl59IL7qh2mF")
    public String ttApiKey;

    @Value("jnwFnKO0UW6UW1gawWt4Y8NwIqMKKCs8VdkOcNLt5DSp")
    public String ttsApiKey;

    @Value("4oZq-pDc8ENTx1qBqgOza4U8eDWYOB4HKkfhbBdp08JA")
    public String asrApiKey;

    @Value("20")
    public Integer corePoolSize;

}
