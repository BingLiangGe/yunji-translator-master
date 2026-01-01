package com.yunjivip.cloud.ws.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/28
 */
@Data
@Component
@ConfigurationProperties(prefix = "dingtalk")
public class DingTalkProperty {

    private String secretKey;

    private String webHook;

}
