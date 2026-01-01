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
 * 语音服务接入商信息实体
 *
 * @author: X-TAN
 * @date: 2021-05-07 18:28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("vsp_info")
public class VspInfo extends Model<VspInfo> {

    /**
     * 主键
     */
    @TableId(value = "vsp_id", type = IdType.AUTO)
    private Long vspId;

    /**
     * 登录/校验用手机号
     */
    @TableField(value = "vsp_biz_id")
    private String vspBizId;

    /**
     * 登录/校验用手机号
     */
    @TableField(value = "mobile")
    private String mobile;

    /**
     * 登录用邮箱账号
     */
    @TableField(value = "email")
    private String email;

    /**
     * 登录控制后台的账号
     */
    @TableField(value = "account")
    private String account;

    /**
     * 登录控制后台的密码
     */
    @TableField(value = "password")
    private String password;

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
