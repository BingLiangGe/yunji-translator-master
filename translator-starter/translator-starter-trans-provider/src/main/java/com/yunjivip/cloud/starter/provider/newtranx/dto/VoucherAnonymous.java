package com.yunjivip.cloud.starter.provider.newtranx.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Voucher
 *
 * @author wangweibin
 * @date 2018/7/28
 */
@Getter
@Setter
@AllArgsConstructor
@ApiModel("匿名用户登录凭证")
public class VoucherAnonymous {

    @ApiModelProperty(value = "昵称", required = true)
    private String nickname;

}
