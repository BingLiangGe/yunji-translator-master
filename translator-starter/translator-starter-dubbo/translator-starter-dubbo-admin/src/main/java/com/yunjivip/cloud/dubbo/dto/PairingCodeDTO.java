package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PairingCodeDTO implements Serializable {
    // 主设备ID
    private String masterDeviceId;
    // 配对码
    private String pairingCode;

    // 当前绑定的从设备列表
    private List<String> slaveDeviceIds;
}
