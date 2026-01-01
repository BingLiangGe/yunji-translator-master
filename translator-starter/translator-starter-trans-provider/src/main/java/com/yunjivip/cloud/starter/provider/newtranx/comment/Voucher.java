package com.yunjivip.cloud.starter.provider.newtranx.comment;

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
@ApiModel("用户登录凭证")
public class Voucher {

    @ApiModelProperty(value = "用户名", required = true)
    private String username;

    @ApiModelProperty(value = "密码", required = true)
    private String password;

}
