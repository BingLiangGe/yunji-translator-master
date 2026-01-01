package com.yunjivip.cloud.starter.provider.youdao.enums;

import lombok.Getter;

@Getter
public enum YoudaoEnum {
    translate("/translate", "/api", "文本翻译"),
    tts("/tts", "/ttsapi", "语音合成"),
    asr("/asr", "/asrapi", "语音识别");
    private String action;
    private String type;
    private String description;

    YoudaoEnum(String action, String type, String description) {
        this.action = action;
        this.type = type;
        this.description = description;
    }
}
