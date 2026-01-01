package com.yunjivip.cloud.starter.provider.microsfot.model;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import lombok.*;

import java.util.List;
import java.util.Optional;

/**
 * MicrosoftTTResponse 微软tt响应
 * <p>
 * Created by mike on 2025/03/24
 */
@Getter
@RequiredArgsConstructor
public class MicrosoftTTResponse {

    private final List<Result> results;

    public SimpleResult getSimpleResult() {
        Result result = CollUtil.getFirst(results);
        if (result == null) return null;
        Translation translation = CollUtil.getFirst(result.getTranslations());
        if (translation == null) return null;
        DetectedLanguage detectedLanguage = result.getDetectedLanguage();
        return new SimpleResult(translation.getText(),
                Optional.ofNullable(detectedLanguage).map(DetectedLanguage::getLanguage).orElse(null),
                translation.getTo());
    }

    @Data
    public static class Result {
        private DetectedLanguage detectedLanguage;
        private List<Translation> translations;
    }

    @Data
    public static class DetectedLanguage {
        private String language; // 自动检测的源语言
        private float score; // 可信度, 0 ~ 1直接，值越低可信度越低
    }

    @Data
    public static class Translation {
        private String text; // 翻译后的文本
        private String to; // 翻译目标语言
    }

    @Getter
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class SimpleResult {
        private String text; // 翻译后的文本
        private String from; // 自动检测的源语言
        private String to; // 翻译目标语言
        @Override
        public String toString() {
            return JSON.toJSONString(this);
        }
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }
}
