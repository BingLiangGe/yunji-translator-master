package com.yunjivip.cloud.api.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文本翻译
 */
@Data
public class TextTranslationPageVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 记录名称
     */
    private String recordName;

    /**
     * 文本的oss地址
     */
    private String txtOssUrl;

    /**
     * 文本的大小（KB）
     */
    private Integer txtSize;

    /**
     * 源语言
     */
    private Integer fromId;

    /**
     * 目标语言
     */
    private Integer toId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
