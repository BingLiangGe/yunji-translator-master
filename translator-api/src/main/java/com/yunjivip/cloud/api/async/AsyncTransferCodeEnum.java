package com.yunjivip.cloud.api.async;

/**
 * AsyncTransferCodeEnum 录音转写异常code
 * <p>
 * Created by mike on 2025/03/26
 *
 * @see Enum
 */
public enum AsyncTransferCodeEnum {
    // 无效的音频格式
    InvalidAudioFormat,
    // 音频文件为空
    EmptyAudioFile,
    // 音频通道与配置不匹配
    BadChannelConfiguration,
    // 音频时长超过最大限制
    AudioLengthLimitExceeded,
    // 语言识别识别的多种语言。 无法确定主导语言
    MultipleLanguagesIdentified,
    // 语言识别无法识别任何语言
    NoLanguageIdentified,
    // 意外错误
    UnexpectedError,
    // 不支持的语言代码
    UnsupportedLanguageCode,
    // 请求过多
    TooManyRequests;

    public static AsyncTransferCodeEnum getByCode(String code) {
        try {
            return AsyncTransferCodeEnum.valueOf(code);
        } catch (Exception e) {
            return UnexpectedError;
        }
    }
}
