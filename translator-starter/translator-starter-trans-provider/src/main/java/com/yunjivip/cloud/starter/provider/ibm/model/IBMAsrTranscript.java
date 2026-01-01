package com.yunjivip.cloud.starter.provider.ibm.model;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/1
 */
@Data
public class IBMAsrTranscript implements Serializable {

    /**
     * 返回的最终结果
     */
    private String transcript;

    /**
     * 准确率
     */
    private Double confidence;

}
