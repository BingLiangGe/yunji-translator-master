package com.yunjivip.cloud.admin.model.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 设备共享
 * <p>
 * Created by mike on 2025/05/16
 */
@Getter
@Setter
@TableName("t_device_share")
public class DeviceShare {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * Appid
     */
    private Long appId;
    /**
     * 设备号
     */
    private String deviceTag;
    /**
     * 配对码
     */
    private String code;
    /**
     * 绑定详情ids，多个逗号隔开
     */
    private String bindIds;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
