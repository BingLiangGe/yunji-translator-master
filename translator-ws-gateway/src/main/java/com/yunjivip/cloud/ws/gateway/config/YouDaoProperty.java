package com.yunjivip.cloud.ws.gateway.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


/**
 * @Title: 有道配置参数实体
 * @Author: X-TAN
 * @Date: 2020/7/17 17:27
 */
@Data
@Component
@ConfigurationProperties(prefix = "youdao")
public class YouDaoProperty {

    @Value("http://openapi.youdao.com")
    private String host;

    @Value("wss://openapi.youdao.com/stream_speech_trans")
    private String realTimeHost;

    @Value("2dd8e49576799825")
    private String appKey;

    @Value("p93Z1jhAVEAUiQ3fTob4U5RMeVt7Y6RH")
    private String secretKey;
}
