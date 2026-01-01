package com.yunjivip.cloud.core.enums;

import com.yunjivip.cloud.core.exceptions.BusinessException;
import org.apache.commons.lang3.StringUtils;

/**
 * wsApicode
 *
 * @author: X-TAN
 * @date: 2021-05-10 09:29
 */
public enum WsApiCodeEnum {

    /**
     * 未知
     */
    UNKNOWN,

    /**
     * 文本翻译
     */
    TT,

    /**
     * 短语音识别
     */
    ASR,

    /**
     * 语音合成
     */
    TTS,

    /**
     * 文本翻译后语音合成
     */
    TS,

    /**
     * 短语音识别后文本翻译
     */
    AT,

    /**
     * 对话翻译
     */
    ATS,

    /**
     * 同声传译
     */
    SATS,

    /**
     * 合并的对话翻译
     */
    MATS,

    /**
     * 查词
     */
    QW,

    /**
     * 分词
     */
    PW,

    /**
     * 语言检测
     */
    LD,
    /**
     * 语音翻译
     */
    VT,
    /**
     * 对话翻译（真正的对话翻译）
     */
    CT,

    /**
     * 控制指令
     */
    CTRL;
    ;

    public static WsApiCodeEnum getAction(String apiCode) {
        if (StringUtils.isBlank(apiCode)) {
            throw new BusinessException(ResponseStatus.METHOD_NOT_ALLOWED, "action不能为空");
        }
        for (WsApiCodeEnum value : WsApiCodeEnum.values()) {
            if (value.name().equals(apiCode.toUpperCase())) {
                return value;
            }
        }
        throw new BusinessException(ResponseStatus.METHOD_NOT_ALLOWED, "错误的API类型：" + apiCode);
    }
}
