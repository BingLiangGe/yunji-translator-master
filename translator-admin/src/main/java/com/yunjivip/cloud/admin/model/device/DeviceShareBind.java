package com.yunjivip.cloud.admin.model.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 设备共享绑定详情
 * <p>
 * Created by mike on 2025/05/16
 */
@Getter
@Setter
@TableName("t_device_share_bind")
public class DeviceShareBind {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 设备号
     */
    private String deviceTag;
    /**
     * 配对主设备
     */
    private String masterDeviceTag;
    /**
     * 设备在线状态：0离线、1在线
     */
    private Boolean online;
    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;
    /**
     * 绑定时间
     */
    private LocalDateTime bindTime;
    /**
     * 解绑时间
     */
    private LocalDateTime unbindTime;
}
