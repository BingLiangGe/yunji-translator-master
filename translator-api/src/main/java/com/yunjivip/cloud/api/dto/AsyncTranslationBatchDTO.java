package com.yunjivip.cloud.api.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 单句文本翻译参数实体
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:53
 */
@Data
public class AsyncTranslationBatchDTO {

    /**
     * 文本内容
     */
    @NotNull(message = "batchTexts不能为空")
    @NotEmpty(message = "batchTexts不能为空")
    private List<BatchDTO> batchTexts;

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
}
