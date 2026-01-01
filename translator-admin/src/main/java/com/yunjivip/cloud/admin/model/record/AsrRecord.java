package com.yunjivip.cloud.admin.model.record;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * ASR记录
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:30
 */
@Data
@Document("asr_record")
public class AsrRecord {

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
     * ip
     */
    @Field("ip")
    private String ip;

    /**
     * 源语言id
     */
    @Field("from")
    private Integer from;

    /**
     * 识别的结果
     */
    @Field("result")
    private String result;

    /**
     * 使用通道的标识
     */
    @Field("channel_code")
    private String channelCode;

    /**
     * 识别是否成功
     */
    @Field("status")
    private Boolean status;

    /**
     * 翻译用到的时间 （毫秒）
     */
    @Field("time")
    private Long time;

    /**
     * 使用者的标识，与appBizId组合作为唯一条件
     */
    @Field("tag")
    private String tag;

    /**
     * 创建时间
     */
    @Field("create_time")
    private LocalDateTime createTime;

}
