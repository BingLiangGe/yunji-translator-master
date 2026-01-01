package com.yunjivip.cloud.starter.provider.google.enums;

import lombok.Getter;

/**
 * google 翻译类型
 */
@Getter
public enum GoogleEnum {
    /**
     * translate 文本翻译，tts语音合成，asr 识别
     */
    translate("/translate", "/language/translate/v2", "文本翻译"),
    tts("/tts", "/tts", "语音合成"),
    asr("/asr", "/asr", "语音识别");
    private String uri;
    private String type;
    private String description;

    GoogleEnum(String uri, String type, String description) {
        this.uri = uri;
        this.type = type;
        this.description = description;
    }

    /**
     * 根据类型获取Enum
     *
     * @param type
     * @return
     */
    public static GoogleEnum getGoogleApi(String type) {
        for (GoogleEnum value : GoogleEnum.values()) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return null;
    }
}
