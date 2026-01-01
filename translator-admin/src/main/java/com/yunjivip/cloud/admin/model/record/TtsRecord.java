package com.yunjivip.cloud.admin.model.record;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * TTS记录
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:30
 */
@Data
@Document("tts_record")
public class TtsRecord {

    /**
     * 唯一序列号
     */
    @Id
    private String id;

    /**
     * 客户端传入的唯一标识
     */
    @Field("seq")
    private String seq;

    /**
     * 业务标识
     * {@link WsApiCodeEnum}
     */
    @Field("action")
    private String action;

    /**
     * app业务id
     */
    @Field("app_biz_id")
    private String appBizId;

    /**
     * 使用者的标识，与appBizId组合作为唯一条件
     */
    @Field("tag")
    private String tag;

    /**
     * ip
     */
    @Field("ip")
    private String ip;

    /**
     * 目标语言id
     */
    @Field("to")
    private Integer to;

    /**
     * 源文本内容
     */
    @Field("content")
    private String content;

    /**
     * 音频合成的地址
     */
    @Field("url")
    private String url;

    /**
     * 使用通道的标识
     */
    @Field("channel_code")
    private String channelCode;

    /**
     * 翻译是否成功
     */
    @Field("status")
    private Boolean status;

    /**
     * 翻译用到的时间
     */
    @Field("time")
    private Long time;

    /**
     * 创建时间
     */
    @Field("create_time")
    private LocalDateTime createTime;
}
