package com.yunjivip.cloud.starter.provider.bigModel.f5tts;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * F5tts 配置
 * <p>
 * Created by mike on 2025/05/26
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties("f5-tts")
public class F5ttsConfig {
    /**
     * f5-tts 接口地址
     */
    private String url;
}
