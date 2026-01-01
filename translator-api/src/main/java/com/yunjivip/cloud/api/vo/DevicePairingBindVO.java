package com.yunjivip.cloud.api.vo;


import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 绑定请求 DTO，增加了校验注解：
 *  - 配对码必须为 2 个大写字母 + 4 个数字
 */
@Data
public class DevicePairingBindVO {


    @NotBlank(message = "从设备ID不能为空")
    private String slaveDeviceId;

    @NotBlank(message = "配对码不能为空")
    @Pattern(
            regexp  = "^[A-Z0-9]{6}$",
            message = "配对码格式不合法，必须为2个大写字母+4个数字"
    )
    private String pairingCode;
}

