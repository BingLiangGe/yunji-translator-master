package com.yunjivip.cloud.admin.model.trans.channel;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/9
 */
@Data
@TableName("trans_region_config")
public class TransRegionConfig extends Model<TransRegionConfig> {

    @TableId
    private Long id;

    @TableField(value = "tag")
    private String tag;

    /**
     * 渠道ID
     */
    @TableField(value = "region_id")
    private Integer regionId;

    /**
     * 设备类型ID
     */
    @TableField(value = "device_type_id")
    private Integer deviceTypeId;

    /**
     * 翻译类型：ASR 、TT、TTS
     */
    @TableField(value = "trans_type")
    private String transType;

    /**
     * 源语言ID
     */
    @TableField(value = "from_id")
    private Integer fromId;

    /**
     * 目标语言
     */
    @TableField(value = "to_id")
    private Integer toId;

    /**
     * 通道code
     */
    @TableField(value = "channel_code")
    private String channelCode;

    /**
     * 是否启用：false 否  true 是
     */
    @TableField(value = "enable")
    private boolean enable;

    @TableField(value = "create_user")
    private String createUser;

    @TableField(value = "create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_user")
    private String updateUser;

    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
