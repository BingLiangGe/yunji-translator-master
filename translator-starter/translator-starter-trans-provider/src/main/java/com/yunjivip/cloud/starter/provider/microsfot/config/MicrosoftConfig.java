package com.yunjivip.cloud.starter.provider.microsfot.config;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.RandomUtil;
import com.microsoft.cognitiveservices.speech.SpeechSynthesisOutputFormat;
import com.yunjivip.cloud.core.loadbalance.strategy.LeastUsedStrategy;
import com.yunjivip.cloud.core.loadbalance.strategy.LoadBalanceStrategy;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * MicrosoftConfig 微软配置
 * <p>
 * Created by mike on 2025/04/10
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties("microsoft")
public class MicrosoftConfig {

    private static String machineId;

    @Autowired
    public void setMachineId(@Value("${machine-id:master}") String machineId) {
        MicrosoftConfig.machineId = machineId;
    }

    /**
     * 语音服务配置
     */
    private Map<String, SpeechConfig> speechConfig = new HashMap<>();
    /**
     * 录音转写配置
     */
    private Transcribe transcribe = new Transcribe();
    /**
     * OpenAi 配置
     */
    private Openai openai = new Openai();
    /**
     * 声音克隆配置
     */
    private VoiceClone voiceClone = new VoiceClone();

    @Data
    public static class SpeechConfig {
        /**
         * TTS 配置
         */
        private Tts tts = new Tts();
        /**
         * ASR 配置
         */
        private Asr asr = new Asr();
        /**
         * VT 配置
         */
        private Vt vt = new Vt();
    }

    public SpeechConfig getUseSpeechConfig() {
        return speechConfig.get(machineId);
    }

    public Tts getTts() {
        return Optional.ofNullable(getUseSpeechConfig()).map(SpeechConfig::getTts).orElseThrow(() -> new RuntimeException("微软【TTS】未配置"));
    }

    public Asr getAsr() {
        return Optional.ofNullable(getUseSpeechConfig()).map(SpeechConfig::getAsr).orElseThrow(() -> new RuntimeException("微软【ASR】未配置"));
    }

    public Vt getVt() {
        return Optional.ofNullable(getUseSpeechConfig()).map(SpeechConfig::getVt).orElseThrow(() -> new RuntimeException("微软【VT】未配置"));
    }

    @Getter
    @Setter
    abstract static class Speech {
        private String[] apiKeys; // 订阅号keys
        private int concurrency = 100; // 并发数
        private Class<? extends LoadBalanceStrategy> loadBalanceStrategy = LeastUsedStrategy.class; // key负载均衡策略
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class Tts extends Speech {
        private long timeoutMs = 5000L; // tts合成超时时间
        private SpeechSynthesisOutputFormat outputFormat = SpeechSynthesisOutputFormat.Audio24Khz48KBitRateMonoMp3; // 合成输出格式
        private boolean preload; // 模型预热
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class Asr extends Speech {
        private boolean frameEnabled; // 开启攒帧
        private int frameSize = 1280; // 帧大小
        private boolean debug; // 是否启用微软ASR调试日志
        private int segmentationSilenceTimeoutMs = 500; // 分段静音超时, 可以设置为 100 到 5000 之间的整数值，默认500
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    public static class Vt extends Speech {
        private boolean frameEnabled; // 开启攒帧
        private int frameSize = 1280; // 帧大小
    }

    @Data
    public static class Transcribe {
        // api-key，多个配置
        private Map<String, String> apiKeys = MapUtil.<String, String>builder()
                .put("japaneast", MicrosoftProperty.transcribeSecretKey)
                .build();
        private Duration timeout = Duration.ofMinutes(5); // 超时时间

        public Map.Entry<String, String> getRandomApiKey() {
            return RandomUtil.randomEle(new ArrayList<>(apiKeys.entrySet()));
        }
    }

    @Data
    public static class Openai {
        private String[] apiKeys; // api-key，多个配置
        private String apiVersion; // api版本号
        private String endpoint; // 端点
        private String deployment; // 部署名
        private String model; // 模型名
        private int maxTokens = 4096; // 默认最大token数
        private Double temperature = 1D; // 默认温度设置，范围[0, 2]
        private Double topP = 1D; // 默认top_p设置，范围[0, 1]

        public String getRandomApiKey() {
            return RandomUtil.randomEle(apiKeys);
        }
    }

    @Data
    public static class VoiceClone {
        private String company; // 用户宣读隐私协议公司名
        private Map<String, String> consents = MapUtil.<String, String>builder()
                .put("en-US", "I  [{voiceName}] am aware that recordings of my voice will be used by [{company}] to create and use a synthetic version of my voice.")
                .put("zh-CN", "我（{voiceName}）确认我的声音将会被（{company}）使用于创建合成版本语音。")
                .build();
    }
}
