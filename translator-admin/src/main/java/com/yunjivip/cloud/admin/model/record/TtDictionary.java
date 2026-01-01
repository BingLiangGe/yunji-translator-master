package com.yunjivip.cloud.admin.model.record;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * TT 字典实体类
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:30
 */
@Data
@Document("tt_dictionary")
public class TtDictionary {

    /**
     * 唯一序列号
     * 源语言id+目标语言id+MD5(去除特殊字符的字符串)
     * from-to-MD5(content)
     */
    @Id
    private String id;

    /**
     * 源文本语言id
     */
    @Field("from")
    private Integer from;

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
     * 目标文本
     */
    @Field("result")
    private String result;

    /**
     * 翻译支持提供者第三方code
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
