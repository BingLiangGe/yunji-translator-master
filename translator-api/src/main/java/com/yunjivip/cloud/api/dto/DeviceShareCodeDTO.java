package com.yunjivip.cloud.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 设备共享code DTO
 * <p>
 * Created by mike on 2025/05/16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceShareCodeDTO {
    /**
     * 配对码
     */
    private String code;
}
