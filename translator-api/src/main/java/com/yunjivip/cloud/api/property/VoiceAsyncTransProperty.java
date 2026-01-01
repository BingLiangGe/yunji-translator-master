package com.yunjivip.cloud.api.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/21
 */
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "async.trans")
@Data
public class VoiceAsyncTransProperty {

    private Integer core;

    private Integer max;
}
