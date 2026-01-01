package com.yunjivip.cloud.core.enums;

import com.yunjivip.cloud.core.exceptions.InnerException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: 音频采样率枚举
 * @Author: X-TAN
 * @Date: 2020/5/12 14:36
 * @Version: 1.0
 */

@Getter
@AllArgsConstructor
public enum AudioRateEnum {

    /**
     * 音频24000采样率
     */
    RATE_24000(24000),

    /**
     * 音频16000采样率
     */
    RATE_16000(16000);

    /**
     *
     */
    private final Integer rate;

    public static AudioRateEnum getEnum(Integer rate) {
        return Stream.of(AudioRateEnum.values())
                .filter(item -> item.getRate().equals(rate))
                .findFirst().orElseThrow(() -> new InnerException("找不到对应的采样率：" + rate + "不存在"));
    }
}
