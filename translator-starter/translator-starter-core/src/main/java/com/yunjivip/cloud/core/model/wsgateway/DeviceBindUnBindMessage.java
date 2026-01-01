package com.yunjivip.cloud.core.model.wsgateway;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备绑定或解绑的消息实体类
 * 用于在绑定或解绑事件时进行消息通知
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceBindUnBindMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主设备ID（主控设备）
     */
    private String masterDeviceId;

    /**
     * 从设备ID（从属设备）
     */
    private String slaveDeviceId;

    /**
     * 配对码（唯一标识一次主从绑定关系）
     */
    private String pairingCode;

    /**
     * 绑定状态：1 = 已绑定，0 = 已解绑
     */
    private Integer status;

    /**
     * 绑定时间（仅 status = 1 时生效）
     */
    private LocalDateTime bindTime;

    /**
     * 解绑时间（仅 status = 0 时生效）
     */
    private LocalDateTime unbindTime;


}
