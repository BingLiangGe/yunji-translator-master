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
public class TransCallbackMessage implements Serializable {

    /**
     * 批次号
     */
    private String batchCode;

    /**
     * 消息唯一标识
     */
    private String seq;

    /**
     * 序号
     */
    private Integer serialNum;

    /**
     * 源语言
     */
    private Integer from;

    /**
     * 目标语言
     */
    private Integer to;

    /**
     * 源语言文本
     */
    private List<String> fromText;

    /**
     * 目标语言文本
     */
    private List<String> toText;
}
