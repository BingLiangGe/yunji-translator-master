package com.yunjivip.cloud.ws.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * rabbitMq参数
 *
 * @author: X-TAN
 * @date: 2024-01-04
 */
@Data
@Configuration
@ConfigurationProperties("rabbit-mq")
public class RabbitMqProperty {

    private String usageCollectionExchange;
    private String usageCollectionRouteKey;

}
