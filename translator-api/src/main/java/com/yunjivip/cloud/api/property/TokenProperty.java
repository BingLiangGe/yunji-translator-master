package com.yunjivip.cloud.api.property;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @Title: 配置参数实体
 * @Author: X-TAN
 * @Date: 2020/7/17 17:27
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "token")
public class TokenProperty {

    /**
     * token过期时间
     */
    @Value("7")
    private long expire;

}
