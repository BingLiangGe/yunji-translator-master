package com.yunjivip.cloud.api.dto;

import lombok.Data;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/21
 */
@Data
public class BatchDTO {

    /**
     * seq
     */
    private String seq;

    /**
     * 文本内容
     */
    private List<String> texts;
}
