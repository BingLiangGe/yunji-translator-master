package com.yunjivip.cloud.dubbo.vo.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TokenVo implements Serializable {
    //token
    private String token;
    //过期时间
    private Long expiresIn;
    //用户昵称
    private String username;
    //用户ID
    private Long userId;
    //账户ID
    private Long accountId;
    //是否设置密码
    private Boolean pwdFlag;
    //刷新token
    private RefreshTokenDTO refreshToken;

    public static TokenVo initToken(String token, Long expire){
        return initToken(token,expire,null);
    }

    public static TokenVo initToken(String token, Long expire, RefreshTokenDTO refreshToken){
        TokenVo tokenVo=new TokenVo();
        tokenVo.setToken(token);
        tokenVo.setExpiresIn(expire);
        tokenVo.setRefreshToken(refreshToken);
        return tokenVo;
    }
}
