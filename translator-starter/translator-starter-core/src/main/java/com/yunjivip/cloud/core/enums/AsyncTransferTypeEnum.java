package com.yunjivip.cloud.core.enums;


import lombok.Getter;

/**
 * 录音转写类型枚举
 *
 * @author: zsl
 * @date: 2021-07-19
 */
public enum AsyncTransferTypeEnum {

    /**
     * 音频文件
     */
    VOICE(0),

    /**
     * 文本文件
     */
    TEXT(1);

    @Getter
    private final Integer type;

    AsyncTransferTypeEnum(Integer type) {
        this.type = type;
    }
}
