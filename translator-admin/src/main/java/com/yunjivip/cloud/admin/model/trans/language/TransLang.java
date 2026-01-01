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
 * 系统语言
 *
 * @author: X-TAN
 * @date: 2021-05-07 19:24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "trans_lang")
public class TransLang extends Model<TransLang> {

    /**
     * 语种id
     */
    @TableId(value = "lang_id", type = IdType.INPUT)
    private Integer langId;

    /**
     * 语种中文名
     */
    @TableField(value = "lang_name_zh")
    private String langNameZh;

    /**
     * 语种英文名
     */
    @TableField(value = "lang_name_en")
    private String langNameEn;

    /**
     * 创建时间
     */
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 创建时间
     */
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
