package com.yunjivip.cloud.api.property;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * 有道ocr配置
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "youdao.ocr")
public class YouDaoOcrProperty implements Serializable {

    @Value(value = "http://openapi.youdao.com/ocrapi")
    private String url;


    @Value(value = "2287e609cbca8b0a")
    private String appKey;

    @Value(value = "ZmBPtM529Juhb9bPxkok6U82vkK5OGXH")
    private String appSecretkey;


}
