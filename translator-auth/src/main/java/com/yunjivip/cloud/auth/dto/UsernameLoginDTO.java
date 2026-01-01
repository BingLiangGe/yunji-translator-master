package com.yunjivip.cloud.auth.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Data
public class UsernameLoginDTO implements Serializable {

    /**
     * 用户名
     */
    @NotBlank
    private String username;

    /**
     * appid
     */
    @NotNull
    private Long appId;

    /**
     * 用户密码
     */
    @NotBlank
    private String password;


}
