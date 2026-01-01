package com.yunjivip.cloud.admin.model.trans.language;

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
 * 微软支持语言表
 *
 * @author: X-TAN
 * @date: 2021-05-10 20:57
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("trans_lang_microsoft")
public class TransLangMicrosoft extends Model<TransLangMicrosoft> {

    @TableId(value = "lang_id", type = IdType.INPUT)
    private Integer langId;

    @TableField(value = "lang_name_zh")
    private String langNameZh;

    @TableField(value = "lang_name_en")
    private String langNameEn;

    @TableField(value = "tt")
    private String tt;

    @TableField(value = "asr")
    private String asr;

    @TableField(value = "tts")
    private String tts;

    @TableField(value = "dialect")
    private String dialect;

    @TableField(value = "voice_name")
    private String voiceName;

    @TableField(value = "voice_name_man")
    private String voiceNameMan;

    @TableField(value = "gender")
    private Integer gender;

    @TableField(value = "tt_enabled")
    private boolean ttEnabled;

    @TableField(value = "asr_enabled")
    private boolean asrEnabled;

    @TableField(value = "tts_enabled")
    private boolean ttsEnabled;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

}
