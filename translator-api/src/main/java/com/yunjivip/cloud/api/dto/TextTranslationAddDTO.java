package com.yunjivip.cloud.api.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 文本翻译
 *
 * @author: X-TAN
 * @date: 2021-06-30 15:33
 */
@Data
public class TextTranslationAddDTO {

    /**
     * 记录名称
     */
    @NotBlank(message = "名称不能为空")
    private String recordName;

    /**
     * 文本的oss地址
     */
    @NotBlank(message = "文本的访问地址不能为空")
    private String txtOssUrl;

    /**
     * 文本的osskey
     */
    @NotBlank(message = "文本的key不能为空")
    private String txtOssKey;

    /**
     * 文本大小（KB）
     */
    @NotNull(message = "文本大小不能为空")
    @Min(value = 1, message = "文本大小不满1KB按照1KB计算")
    private Integer txtSize;

    /**
     * 源语言id
     */
    @NotNull(message = "源语言id不能为空")
    @Min(value = 1, message = "源语言id不合法")
    private Integer fromId;

    /**
     * 目标语言id
     */
    @NotNull(message = "目标语言id不能为空")
    @Min(value = 1, message = "目标语言id不合法")
    private Integer toId;

}
