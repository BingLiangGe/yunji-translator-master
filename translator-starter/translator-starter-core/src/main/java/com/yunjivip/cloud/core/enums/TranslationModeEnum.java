package com.yunjivip.cloud.core.enums;

/**
 * 语音服务种类
 *
 * @author: X-TAN
 * @date: 2021-05-08 15:25
 */
public enum TranslationModeEnum {

    /**
     * 文字转文字
     */
    TT,

    /**
     * 音频转文字
     */
    ASR,

    /**
     * 文字转音频
     */
    TTS,

    /**
     * 语言检测
     */
    LD,

    /**
     * 查词
     */
    QW,

    /**
     * 分词
     */
    PW,

    /**
     * 语言翻译
     */
    VT,

    /**
     * 对话翻译
     */
    CT,
    ;

    public static TranslationModeEnum getEnum(String name) {
        for (TranslationModeEnum value : TranslationModeEnum.values()) {
            if (value.name().equalsIgnoreCase(name)) {
                return value;
            }
        }
        return null;
    }
}
