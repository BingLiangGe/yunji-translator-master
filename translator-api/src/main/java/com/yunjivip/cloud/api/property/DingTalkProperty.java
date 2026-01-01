package com.yunjivip.cloud.api.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/28
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "dingtalk")
public class DingTalkProperty {

    private String secretKey;

    private String webHook;

}
