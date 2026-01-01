package com.yunjivip.cloud.api.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 语音速记
 *
 * @author: X-TAN
 * @date: 2021-06-29 18:26
 */
@Data
public class PhoneticShorthandPageVO{

    /**
     * 主键
     */
    private Long id;

    /**
     * 记录名称
     */
    private String recordName;

    /**
     * 音频的oss地址
     */
    private String voiceOssUrl;

    /**
     * 文本的oss地址
     */
    private String txtOssUrl;

    /**
     * 音频时长（秒）
     */
    private Integer voiceTime;

    /**
     * 音频大小（KB）
     */
    private Integer voiceSize;

    /**
     * 文本大小（KB）
     */
    private Integer txtSize;

    /**
     * 语言id
     */
    private Integer langId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
