package com.yunjivip.cloud.admin.model.trans.channel;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
@TableName(value = "trans_default_support")
@Data
public class TransDefaultSupport extends Model<TransDefaultSupport> {

    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;

    /**
     * 通道名称
     */
    @TableField(value = "channel")
    private String channel;

    /**
     * 模型名称
     */
    @TableField(value = "model")
    private String model;

    /**
     * 源语言名称
     */
    @TableField(value = "from_lang_name")
    private String fromLangName;

    /**
     * 源语言ID
     */
    @TableField(value = "from_lang_id")
    private Integer fromLangId;

    /**
     * 源语言代码
     */
    @TableField(value = "from_lang_code")
    private String fromLangCode;

    /**
     * 目标语言名称
     */
    @TableField(value = "to_lang_name")
    private String toLangName;

    /**
     * 目标语言ID
     */
    @TableField(value = "to_lang_id")
    private Integer toLangId;

    /**
     * 目标语言代码
     */
    @TableField(value = "to_lang_code")
    private String toLangCode;

    @TableField(value = "enabled")
    private Boolean enabled;

    @Version
    private Integer version;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "create_user")
    private String createUser;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    @TableField(value = "update_user")
    private String updateUser;


}
