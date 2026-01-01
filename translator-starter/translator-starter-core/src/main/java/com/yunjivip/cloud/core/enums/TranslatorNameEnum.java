package com.yunjivip.cloud.core.enums;


import com.yunjivip.cloud.core.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: 翻译者服务名
 * @Author: X-TAN
 * @Date: 2020/4/2 17:40
 */
@Getter
@AllArgsConstructor
public enum TranslatorNameEnum {
    /**
     * IBM
     */
    IBM,

    /**
     * 百度
     */
    BAIDU,

    /**
     * 谷歌
     */
    GOOGLE,

    /**
     * 微软
     */
    MICROSOFT,

    /**
     * 有道
     */
    YOUDAO,

    /**
     * 小牛
     */
    NIU,

    /**
     * 科大讯飞
     */
    IFLYTEK,

    /**
     * 新译
     */
    NEWTRANX,

    /**
     * 图灵
     */
    TURING;

    /**
     * 获取翻译者
     *
     * @param name
     * @return
     */
    public static TranslatorNameEnum getTranslatorName(String name) {
        return Stream.of(TranslatorNameEnum.values())
                .filter(item -> item.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND));
    }
}
