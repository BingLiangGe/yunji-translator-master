package com.yunjivip.cloud.dubbo.po.record;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * TTS 字典实体类
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:30
 */
@Data
public class TtsDictionaryDubboPO implements Serializable {

    /**
     * 目标文本语言id
     */
    private Integer to;

    /**
     * 源文本
     */
    private String content;

    /**
     * 音频地址
     */
    private String url;

    /**
     * 音频合成提供方Code
     */
    private String channelCode;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;
}
