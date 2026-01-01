package com.yunjivip.cloud.starter.provider.microsfot.enums;

import lombok.Getter;

@Getter
public enum MicrosoftEnum {
    translate("/translate", "/translate", "文本翻译"),
    tts("/tts", "/cognitiveservices/v1", "语音合成"),
    asr("/asr", "/asr", "语音识别"),
    authentication("/auth", "/sts/v1.0/issueToken", "鉴权");
    private String action;
    private String type;
    private String description;

    MicrosoftEnum(String action, String type, String description) {
        this.action = action;
        this.type = type;
        this.description = description;
    }
}
