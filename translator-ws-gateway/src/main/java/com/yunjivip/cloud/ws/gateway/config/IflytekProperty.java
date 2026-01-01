package com.yunjivip.cloud.ws.gateway.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 科大讯飞配置文件
 *
 * @author: X-TAN
 * @date: 2024-09-04
 */
@Data
@Component
@ConfigurationProperties(prefix = "ifytek.asr")
@RefreshScope
public class IflytekProperty {

    @Value("7993de0a")
    private String appId;

    @Value("6e8248ad9e80c8102cb509b60a521037")
    private String apiKey;

    @Value("YzFmYWM4MWJmOGNhZmQyMWVjOWIzYjBh")
    private String apiSecret;
    /**
     * 每次发送给第三方的数据大小
     */
    @Value("1280")
    protected Integer limitSendThirdAsrStreamSize;
    /**
     * 每次发送给三方的时间间隔
     */
    @Value("10")
    protected Integer limitSendThirdAsrStreamIntervalTime;

}
