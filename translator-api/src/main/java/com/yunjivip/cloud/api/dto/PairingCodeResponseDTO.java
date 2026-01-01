package com.yunjivip.cloud.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 配对码返回对象，包含主设备 ID 和配对码内容
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PairingCodeResponseDTO {

    /**
     * 主设备序列号
     */
    private String masterDeviceId;
    /**
     * 配对码（如：AB1234）
     */
    private String pairingCode;

    // 当前绑定的从设备列表
    private List<String> slaveDeviceIds;
}
