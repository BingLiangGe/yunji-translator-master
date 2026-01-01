package com.yunjivip.cloud.admin.property;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * 小牛配置类
 *
 * @author: X-TAN
 * @date: 2021-05-14 14:53
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "niu")
public class NiuProperty {
    @Value("http://api.niutrans.com")
    private String host;

    @Value("7173e4167302b6dc7d20db276d204e48")
    private String apiKey;
}
