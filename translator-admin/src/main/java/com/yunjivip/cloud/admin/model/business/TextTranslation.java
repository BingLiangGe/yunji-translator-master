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
 * 文本翻译
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("trans_text_translation")
public class TextTranslation extends Model<TextTranslation> {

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
     * 文件的osskey
     */
    @Field("txt_oss_key")
    private String txtOssKey;

    /**
     * 文本的oss地址
     */
    @Field("txt_oss_url")
    private String txtOssUrl;

    /**
     * 文本的大小（KB）
     */
    @Field("txt_size")
    private Integer txtSize;

    /**
     * 源语言
     */
    @Field("from_id")
    private Integer fromId;

    /**
     * 目标语言
     */
    @Field("to_id")
    private Integer toId;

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
