package com.yunjivip.cloud.api.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * RecordingToTextProperty 录音转写配置属性
 * <p>
 * Created by mike on 2025/03/22
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties("recoding-to-text")
public class RecordingToTextProperty {

    /**
     * ws地址
     **/
    private String wsUrl = "ws://localhost:30336";
}
