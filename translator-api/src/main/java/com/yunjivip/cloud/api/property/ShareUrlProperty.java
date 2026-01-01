package com.yunjivip.cloud.api.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @author John
 * @since 2021/9/28 17:17
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "share")
public class ShareUrlProperty {

    private String url;
}
