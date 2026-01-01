package com.yunjivip.cloud.dubbo.vo.admin;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * AdminTokenVo 管理员令牌vo
 * <p>
 * Created by mike on 2024/11/10
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdminTokenVo implements Serializable {
    //appId
    private Long appId;
    //token
    private String token;
    //过期时间
    private Long expiresIn;
    //用户昵称
    private String username;
}
