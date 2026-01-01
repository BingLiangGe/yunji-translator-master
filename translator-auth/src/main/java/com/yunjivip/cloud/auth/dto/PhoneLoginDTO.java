package com.yunjivip.cloud.auth.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
@Data
public class PhoneLoginDTO implements Serializable {

    /**
     * 手机号码
     */
    private String phone;

    private Long appId;

    /**
     * 验证码
     */
    private String verifyCode;


}
