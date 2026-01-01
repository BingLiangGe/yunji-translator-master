package com.yunjivip.cloud.ws.gateway.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 科大讯飞配置文件
 *
 * @author: X-TAN
 * @date: 2024-09-04
 */
@Data
@Component
@ConfigurationProperties(prefix = "ifytek.rtsr")
@RefreshScope
public class IflytekRtsrProperty {

    @Value("7993de0a")
    private String appId;

    @Value("ef94a2889ba5e17ec5f5306589faf064")
    private String apiKey;

    /**
     * 每次发送给第三方的数据大小
     */
    @Value("1280")
    protected Integer limitSendThirdAsrStreamSize;
    /**
     * 每次检测发送给三方的时间间隔
     */
    @Value("5")
    protected Integer limitSendThirdAsrStreamIntervalTime;

}
