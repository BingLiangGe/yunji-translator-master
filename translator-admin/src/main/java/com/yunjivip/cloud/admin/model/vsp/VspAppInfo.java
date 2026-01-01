package com.yunjivip.cloud.admin.model.vsp;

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
 * 语音服务接入商app信息实体
 *
 * @author: X-TAN
 * @date: 2021-05-07 18:20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("vsp_app_info")
public class VspAppInfo extends Model<VspAppInfo> {

    /**
     * appId
     */
    @TableId(value = "app_id", type = IdType.AUTO)
    private Long appId;

    /**
     * app业务id
     */
    @TableField(value = "app_biz_id")
    private String appBizId;


    /**
     * 语音服务接入商id
     */
    @TableField(value = "vsp_id")
    private Long vspId;

    /**
     * Aes秘钥
     */
    @TableField(value = "app_key")
    private String appKey;

    /**
     * Aes偏移量秘钥
     */
    @TableField(value = "iv_secret_key")
    private String ivSecretKey;

    /**
     * app描述
     */
    @TableField(value = "memo")
    private String memo;

    /**
     * app名称
     */
    @TableField(value = "app_name")
    private String appName;

    /**
     * app图标访问地址
     */
    @TableField(value = "app_pic_url")
    private String appPicUrl;

    /**
     * 创建时间
     */
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
