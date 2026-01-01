package com.yunjivip.cloud.dubbo.po.record;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * TT 字典实体类
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:30
 */
@Data
public class TtDictionaryDubboPO implements Serializable {

    /**
     * 源文本语言id
     */
    private Integer from;

    /**
     * 目标文本语言id
     */
    private Integer to;

    /**
     * 源文本
     */
    private String content;

    /**
     * 目标文本
     */
    private String result;

    /**
     * 结果提供者
     */
    private String channelCode;

    /**
     * 是否是批量翻译
     */
    private boolean batch;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;
}
