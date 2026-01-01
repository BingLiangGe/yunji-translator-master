package com.yunjivip.cloud.gateway.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/28
 */
@Data
@ConfigurationProperties(prefix = "ignore")
@Configuration
@RefreshScope
public class IgnoreProperties {


    private List<String> urls;
}
