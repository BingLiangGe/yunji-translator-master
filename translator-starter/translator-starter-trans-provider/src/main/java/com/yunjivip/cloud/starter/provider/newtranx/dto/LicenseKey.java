package com.yunjivip.cloud.starter.provider.newtranx.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Voucher
 *
 * @author wangweibin
 * @date 2018/7/28
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("用户授权码")
public class LicenseKey {

    @ApiModelProperty(value = "授权码", required = true)
    private String licenseKey;

    @ApiModelProperty(value = "设备 ID", required = true)
    private String equipmentId;

}
