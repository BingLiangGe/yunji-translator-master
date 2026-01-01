package com.yunjivip.cloud.api.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * OCR识别参数实体
 *
 * @author: X-TAN
 * @date: 2021-06-08 14:18
 */
@Data
public class OcrDTO {

    @NotBlank(message = "seq不能为空")
    private String seq;

    /**
     * 语言ID
     */
    private Integer langId;

}
