package com.yunjivip.cloud.admin.model;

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
 * ws接口权限信息实体
 *
 * @author: X-TAN
 * @date: 2021-05-07 19:13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ws_api_info")
public class WsApiInfo extends Model<WsApiInfo> {

    /**
     * 主键 apiCode
     */
    @TableId(value = "api_code", type = IdType.INPUT)
    private String apiCode;

    /**
     * api名称
     */
    @TableField(value = "api_name")
    private String apiName;

    /**
     * 描述
     */
    @TableField(value = "remark")
    private String memo;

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
