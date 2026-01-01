package com.yunjivip.cloud.dubbo.vo.record;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/19
 */
@Data
public class TtRecordVO implements Serializable {

    /**
     * 记录ID
     */
    private String id;

    /**
     * 客户端唯一标识
     */
    private String seq;

    /**
     * 是否批量TT
     */
    private boolean batch;

    /**
     * 源语言
     */
    private Integer from;

    /**
     * 目标语言
     */
    private Integer to;

    /**
     * 源内容
     */
    private String content;

    /**
     * 翻译内容
     */
    private String result;

    /**
     * 耗时
     */
    private Long time;

    /**
     * 是否翻译成功
     */
    private Boolean status;

    /**
     * 任务状态：-1 失败，0 进行中，1成功
     */
    private Integer taskState;
}
