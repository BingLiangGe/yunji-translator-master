package com.yunjivip.cloud.dubbo.vo.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 刷新token DTO
 * <p>
 * Created by mike on 2025/04/23
 *
 * @see Serializable
 */
@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RefreshTokenDTO implements Serializable {

    //刷新token
    private String token;
    //过期时间
    private Long expiresIn;
}
