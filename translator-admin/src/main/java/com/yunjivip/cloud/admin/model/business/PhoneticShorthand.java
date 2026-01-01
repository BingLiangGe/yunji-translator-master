package com.yunjivip.cloud.admin.model.business;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * 语音速记
 *
 * @author: X-TAN
 * @date: 2021-06-29 18:26
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("trans_phonetic_shorthand")
public class PhoneticShorthand extends Model<PhoneticShorthand> {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * app业务id
     */
    @Field("app_biz_id")
    private String appBizId;

    /**
     * 唯一标识（设备号/手机号/用户id）
     */
    @Field("tag")
    private String tag;

    /**
     * 记录名称
     */
    @Field("record_name")
    private String recordName;

    /**
     * 音频的oss地址
     */
    @Field("voice_oss_url")
    private String voiceOssUrl;

    /**
     * 文本的oss地址
     */
    @Field("txt_oss_url")
    private String txtOssUrl;

    /**
     * 音频的osskey
     */
    @Field("voice_oss_key")
    private String voiceOssKey;

    /**
     * 文本的osskey
     */
    @Field("txt_oss_key")
    private String txtOssKey;

    /**
     * 音频时长（秒）
     */
    @Field("voice_time")
    private Integer voiceTime;

    /**
     * 音频大小（KB）
     */
    @Field("voice_size")
    private Integer voiceSize;

    /**
     * 文本大小（KB）
     */
    @Field("txt_size")
    private Integer txtSize;

    /**
     * 语言id
     */
    @Field("lang_id")
    private Integer langId;

    /**
     * 是否软删除
     */
    @Field("is_del")
    private Boolean isDel;

    @Field("create_time")
    private LocalDateTime createTime;

    @Field("update_time")
    private LocalDateTime updateTime;


}
