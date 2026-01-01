package com.yunjivip.cloud.admin.model.trans.channel;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 语音服务第三方实体
 *
 * @author: X-TAN
 * @date: 2021-05-07 19:16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "trans_channel")
public class TransChannel extends Model<TransChannel> {

    /**
     * 主键
     */
    @TableId(value = "channel_id", type = IdType.AUTO)
    private Integer channelId;

    private Integer status;

    /**
     * 通道名称
     */
    @TableField(value = "channel_name")
    private String channelName;

    /**
     * 通道code
     */
    @TableField(value = "channel_code")
    private String channelCode;

    /**
     * 通道tts请求返回的音频格式
     */
    @TableField(value = "tts_url_audio_formats")
    private String ttsUrlAudioFormats;

    /**
     * 通道支持异步转写的音频格式
     */
    @TableField(value = "asr_audio_formats")
    private String asrAudioFormats;

    /**
     * 创建时间
     */
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
