package com.yunjivip.cloud.api.message;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/2/10
 */
@Data
public class TransProviderMessage implements Serializable {


    private String batchCode;

    private String seq;

    private Integer serialNum;

    private Integer from;

    private Integer to;

    private List<String> texts;

    /**
     * 已重试次数
     */
    private Integer retry=0;

    @Override
    public String toString() {
        return "TransProviderMessage{" +
                "batchCode=" + batchCode +
                ", seq='" + seq + '\'' +
                ", serialNum=" + serialNum +
                ", from=" + from +
                ", to=" + to +
                ", texts='" + texts + '\'' +
                ", retry=" + retry +
                '}';
    }
}
