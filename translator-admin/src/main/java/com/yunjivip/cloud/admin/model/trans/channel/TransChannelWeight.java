package com.yunjivip.cloud.admin.model.trans.channel;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * 第三方权重
 *
 * @author: X-TAN
 * @date: 2021-05-07 19:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "trans_channel_weight")
public class TransChannelWeight extends Model<TransChannelWeight> {

    /**
     * 翻译服务类型 {@link com.yunjivip.cloud.core.enums.TranslationModeEnum}
     */
    @TableField(value = "trans_type")
    private String transType;

    /**
     * 对应的渠道code  {@link com.yunjivip.cloud.core.enums.TranslatorNameEnum}
     */
    @TableField(value = "channel_code")
    private String channelCode;

    /**
     * 权重
     */
    @TableField(value = "weight")
    private Integer weight;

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
