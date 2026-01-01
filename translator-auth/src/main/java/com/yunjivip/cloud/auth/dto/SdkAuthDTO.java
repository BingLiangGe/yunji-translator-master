package com.yunjivip.cloud.auth.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/31
 */
@Data
public class SdkAuthDTO implements Serializable {

    /**
     * 版本号
     */
    private String version;

    /**
     * 签名  sign= MD5.md5(appId+salt+tag+ApiKey);
     */
    @NotBlank
    private String sign;

    /**
     * 随机数 =时间戳
     */
    @NotBlank
    private String salt;


    /**
     * appID
     */
    @NotNull
    private Long appId;

    /**
     * 使用者唯一标识
     */
    @NotBlank
    private String tag;

    /**
     * 场景
     * @see com.yunjivip.cloud.core.enums.WsUseSceneEnum
     */
    private String scene;


}
