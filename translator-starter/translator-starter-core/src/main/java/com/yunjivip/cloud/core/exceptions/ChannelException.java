package com.yunjivip.cloud.core.exceptions;

import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Getter;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Getter
public class ChannelException extends RuntimeException {

    /**
     * 当前使用的翻译模型
     */
    private TranslationModeEnum translationModeEnum;

    /**
     * 当前使用的翻译通道名称
     */
    private TranslatorNameEnum translatorNameEnum;

    /**
     * 源语言ID
     */
    private Integer from;

    /**
     * 目标语言ID
     */
    private Integer to;

    /**
     * 音频格式
     */
    private String audioFormat;

    public ChannelException(TranslationModeEnum translationModeEnum, TranslatorNameEnum translatorNameEnum, Integer from, Integer to, String audioFormat) {
        this.translationModeEnum=translationModeEnum;
        this.translatorNameEnum=translatorNameEnum;
        this.from=from;
        this.to=to;
        this.audioFormat=audioFormat;
    }



}
