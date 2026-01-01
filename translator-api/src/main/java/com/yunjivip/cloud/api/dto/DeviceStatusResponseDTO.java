package com.yunjivip.cloud.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 设备状态查询结果 DTO（Dubbo 层）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceStatusResponseDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否为主机 */
    private boolean master;
    /** 是否已绑定 */
    private boolean bound;
    /** 主机已绑定的子机列表，仅当 master=true 且 bound=true 时返回 */
    private List<String> slaveDeviceIds;

}
