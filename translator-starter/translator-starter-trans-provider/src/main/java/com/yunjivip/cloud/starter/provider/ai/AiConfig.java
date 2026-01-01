package com.yunjivip.cloud.starter.provider.ai;

import cn.hutool.core.util.RandomUtil;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * AiConfig ai配置
 * <p>
 * Created by mike on 2025/04/17
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties("ai")
public class AiConfig {
    /**
     * 提供商
     **/
    private String provider;
    /**
     * OpenAi 配置
     */
    private Openai openai = new Openai();

    @Data
    public static class Openai {
        private String[] apiKeys; // api-key，多个配置
        private String apiVersion; // api版本号
        private String endpoint; // 端点
        private String deployment; // 部署名
        private String model; // 模型名
        private int maxTokens = 4096; // 默认最大token数
        private Double temperature = 1D; // 默认温度设置，范围[0, 2]
        private Double topP= 1D; // 默认top_p设置，范围[0, 1]

        public String getRandomApiKey() {
            return RandomUtil.randomEle(apiKeys);
        }
    }
}
