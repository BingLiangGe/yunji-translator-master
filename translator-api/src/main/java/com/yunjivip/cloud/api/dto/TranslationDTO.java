package com.yunjivip.cloud.api.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 单句文本翻译参数实体
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:53
 */
@Data
public class TranslationDTO {

    /**
     * 文本内容
     */
    @NotBlank(message = "text不能为空")
    private String text;

    /**
     * 源语言id
     */
    @NotNull(message = "from不能为空或者为0")
    @Min(value = 1, message = "from不能为空或者为0")
    private Integer from;

    /**
     * 目标语言id
     */
    @NotNull(message = "to不能为空或者为0")
    @Min(value = 1, message = "to不能为空或者为0")
    private Integer to;

    /**
     * 是否开启tts
     */
    private boolean ttsEnable;

    /**
     * tts格式
     */
    private String ttsFormat;

    /**
     * tts声音：0:系统默认 1:女声音 2:男声
     */
    private Integer sound;
}
