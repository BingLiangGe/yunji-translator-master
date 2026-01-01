package com.yunjivip.cloud.api.property;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @Title: 谷歌配置参数实体
 * @Author: caish
 * @Date: 2021-07-12
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "google")
public class GoogleProperty {
    @Value("https://translation.googleapis.com")
    private String host;

    @Value("AIzaSyAJhXg8dVPWm_QRDybP4NPYn6vgRrEDtsY")
    private String apiKey;
}
