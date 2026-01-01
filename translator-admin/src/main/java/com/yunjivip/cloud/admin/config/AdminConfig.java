package com.yunjivip.cloud.admin.config;

import com.yunjivip.cloud.admin.property.AdminProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AdminConfig admin配置
 * <p>
 * Created by mike on 2024/11/11
 */
@Configuration
@EnableConfigurationProperties(AdminProperties.class)
public class AdminConfig {
}
