package com.yunjivip.cloud.starter.provider.microsfot;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.thread.ExecutorBuilder;
import cn.hutool.core.thread.NamedThreadFactory;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import com.yunjivip.cloud.starter.provider.microsfot.config.MicrosoftConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * MicrosoftTranscribeServer 微软快速停录api
 * <p>
 * Created by mike on 2025/03/22
 */
@Slf4j
@Component
public class MicrosoftTranscribeServer {

    private final ThreadPoolExecutor workerPool = ExecutorBuilder.create()
            .setCorePoolSize(Runtime.getRuntime().availableProcessors() * 2)
            .setMaxPoolSize(100)
            .setKeepAliveTime(3, TimeUnit.MINUTES)
            .setWorkQueue(new LinkedBlockingQueue<>(1000))
            .setThreadFactory(new NamedThreadFactory("microsoft-trans-text-", true))
            .setHandler(new ThreadPoolExecutor.CallerRunsPolicy())
            .build();
    @Autowired
    private MicrosoftConfig microsoftConfig;

    @PreDestroy
    void destroy() {
        workerPool.shutdown();
    }

    private static final List<String> supportLanguages = Arrays.asList("de-DE", "en-GB", "en-IN", "en-US",
            "es-ES", "es-MX", "fr-FR", "hi-IN", "it-IT", "ja-JP", "ko-KR", "pt-BR", "zh-CN");

    public String getSupportedLanguage(String language) {
        if (supportLanguages.contains(language) || "it-CH".equals(language)) {
            return language;
        }
//        for (String supportLanguage : supportLanguages) {
//            double similar = TextSimilarity.similar(supportLanguage, language);
//            if (similar >= 0.3) {
//                return supportLanguage;
//            }
//        }
        return null;
    }

    /**
     * 同步转写
     *
     * @param input     输入流
     * @param sid       sid
     * @param languages 需要识别的期望语言
     */
    public JSONObject recordingToText(File input, String sid, List<String> languages) {
        long startTime = System.currentTimeMillis();
        MicrosoftConfig.Transcribe transcribe = microsoftConfig.getTranscribe();
        try {
            languages = CollUtil.defaultIfEmpty(languages, supportLanguages);
            Map.Entry<String, String> apiKey = transcribe.getRandomApiKey();
            HttpRequest request = HttpUtil.createPost(String.format(MicrosoftProperty.transcribeSecretKeyHost, apiKey.getKey()))
                    .contentType(ContentType.MULTIPART.getValue())
                    .timeout((int) transcribe.getTimeout().toMillis())
                    .header("Ocp-Apim-Subscription-Key", apiKey.getValue())
                    .form("audio", input)
//                    .form("diarization", "{\"maxSpeakers\": 3, \"enabled\": true}")
                    .form("definition", new JSONObject().fluentPut("locales", languages).toJSONString());
            try (HttpResponse response = request.execute()) {
                String body = response.body();
                if (response.isOk() && StrUtil.isNotBlank(body)) {
                    JSONObject data = JSON.parseObject(body);
                    if (data.get("code") != null) {
                        log.error("==> 微软快速转录请求失败, sid: {}, languages: {}, response: {}", sid, languages, data);
                    } else {
                        log.info("==》微软快速转录，请求成功 sid: {}, languages: {}", sid, languages);
                    }
                    return data;
                }
                log.error("==> 微软快速转录请求失败, sid: {}, languages: {}, status: {}, body: {}", sid,
                        languages, response.getStatus(), body);
            } catch (Exception e) {
                log.error("==》微软快速转录失败, sid: {}, languages: {}, 配置超时: {}", sid, languages, transcribe.getTimeout(), e);
            }
            return null;
        } finally {
            log.info("===> 微软快速录音转写, 执行结束。耗时：{} ms", System.currentTimeMillis() - startTime);
        }
    }

    public static void main(String[] args) {
        File input = FileUtil.file("/Users/mike/Downloads/1752719747715.mp3");

        MicrosoftTranscribeServer server = new MicrosoftTranscribeServer();
        JSONObject jsonObject = server.recordingToText(input, "111", supportLanguages);
        System.err.println(CollUtil.isEmpty(jsonObject));
    }
}
