package com.yunjivip.cloud.starter.provider.microsfot.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Getter
@Builder
public class MicrosoftTTRequest implements Serializable {

    /**
     * 内容
     */
    private final String text;

    /**
     * 批量内容
     */
    private final List<String> texts;

    /**
     * 源语言code
     */
    private final String sourcesLanguageCode;

    /**
     * 目标语言code
     */
    private final String targetLanguageCode;

    public List<String> getTexts() {
        return Optional.ofNullable(texts).orElseGet(() ->
                Optional.ofNullable(text).map(Collections::singletonList)
                        .orElseGet(Collections::emptyList));
    }
}
