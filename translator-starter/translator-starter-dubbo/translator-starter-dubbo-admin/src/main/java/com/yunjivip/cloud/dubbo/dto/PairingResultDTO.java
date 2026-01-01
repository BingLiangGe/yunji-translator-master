package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 主从设备配对结果数据传输对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PairingResultDTO implements Serializable {
    /**
     * 主设备序列号
     */
    private String masterDeviceId;
    /**
     * 从设备序列号
     */
    private String slaveDeviceId;
    /**
     * 配对码
     */
    private String pairingCode;
}
