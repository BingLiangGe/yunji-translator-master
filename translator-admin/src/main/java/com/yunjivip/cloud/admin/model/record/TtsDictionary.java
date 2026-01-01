package com.yunjivip.cloud.admin.model.record;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * TTS 字典实体类
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:30
 */
@Data
@Document("tts_dictionary")
public class TtsDictionary {

    /**
     * 唯一序列号
     * 目标语言id+MD5(去除特殊字符的字符串)
     * from-to-MD5(content)
     */
    @Id
    private String id;

    /**
     * 目标文本语言id
     */
    @Field("to")
    private Integer to;

    /**
     * 源文本
     */
    @Field("content")
    private String content;

    /**
     * 音频地址
     */
    @Field("url")
    private String url;

    /**
     * 音频合成支持第三方通道code
     */
    @Field("channel_code")
    private String channelCode;

    /**
     * 创建时间
     */
    @Field("create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @Field("update_time")
    private LocalDateTime updateTime;
}
