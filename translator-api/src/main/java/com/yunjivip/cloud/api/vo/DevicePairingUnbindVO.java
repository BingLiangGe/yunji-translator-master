package com.yunjivip.cloud.api.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DevicePairingUnbindVO {

    @NotBlank(message = "主设备ID不能为空")
    private String masterDeviceId;

    @NotBlank(message = "从设备ID不能为空")
    private String slaveDeviceId;
}