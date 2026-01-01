package com.yunjivip.cloud.admin.model.trans;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO 翻译告警配置
 * @date 2021/12/29
 */
@Data
@TableName(value = "trans_alarm_config")
public class TransAlarmConfig implements Serializable {

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    @TableField(value = "channel_code")
    private String channelCode;

    @TableField(value = "mode")
    private String mode;

    @TableField(value = "alarm_count")
    private Integer alarmCount;

    @TableField(value = "trigger_timing")
    private Integer triggerTiming;

    @TableField(value = "fail_count")
    private Integer failCount;

    @TableField(value = "enabled")
    private boolean enabled;

}
