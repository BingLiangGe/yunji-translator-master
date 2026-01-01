package com.yunjivip.cloud.starter.provider.microsfot.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 查询第三方语言支持返回数据实体
 *
 * @author: X-TAN
 * @date: 2021-05-10 21:11
 */
@Data
public class MicrosoftVTTransLangDto implements Serializable {

    /**
     * 语言id
     */
    private Integer langId;

    /**
     * 语言code
     */
    private String languageCode;

    /**
     * 方言code
     */
    private String dialectCode;

    /**
     * 音频选择
     */
    private String voiceName;

    /**
     * 男女声
     */
    private Integer gender;

    /**
     * tt是否启用
     */
    private Boolean ttEnabled;

    /**
     * asr是否启用
     */
    private Boolean asrEnabled;

    /**
     * tts是否启用
     */
    private Boolean ttsEnabled;
}
