package com.yunjivip.cloud.ws.gateway.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Title: 谷歌配置参数实体
 * @Author: caish
 * @Date: 2021-07-12
 */
@Data
@Component
@ConfigurationProperties(prefix = "google")
public class GoogleProperty {
    @Value("https://translation.googleapis.com")
    private String host;

    @Value("AIzaSyAMavBBYxGifiaop-K4-_hd9y_WskY9FrY")
    private String apiKey;
}
