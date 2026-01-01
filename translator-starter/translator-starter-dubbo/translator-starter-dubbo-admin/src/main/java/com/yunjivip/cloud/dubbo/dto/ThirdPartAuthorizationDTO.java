package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/9
 */
@Data
public class ThirdPartAuthorizationDTO implements Serializable {

    /**
     * AppID
     */
    private Long appId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * ApiKey
     */
    private String apiKey;

    /**
     * 签名   sign= MD5(appId+apiKey+salt+userId)
     */
    private String sign;

    /**
     * 随机数
     */
    private String salt;

}
