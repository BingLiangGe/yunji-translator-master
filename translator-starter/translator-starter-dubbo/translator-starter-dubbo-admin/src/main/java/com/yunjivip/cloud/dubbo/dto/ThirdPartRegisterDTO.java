package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/9
 */
@Data
public class ThirdPartRegisterDTO implements Serializable {

    /**
     * 用户昵称
     */
    private String username;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * appID
     */
    private Long appId;

    /**
     * apiKey
     */
    private String apiKey;

    /**
     * 签名 sign=MD5(appid+apiKey+phone+salt)
     */
    private String sign;

    /**
     * 随机数（时间戳）
     */
    private String salt;

}
