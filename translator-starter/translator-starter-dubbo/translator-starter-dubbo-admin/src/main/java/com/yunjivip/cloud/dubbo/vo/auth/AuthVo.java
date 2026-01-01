package com.yunjivip.cloud.dubbo.vo.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/31
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthVo implements Serializable {


    private List<CloudAppFunctionVO> funcList;


    private TokenVo funcToken;


    public static AuthVo initAuth(TokenVo tokenVo,List<CloudAppFunctionVO> funcVos){
        AuthVo authVo=new AuthVo();
        authVo.setFuncList(funcVos);
        authVo.setFuncToken(tokenVo);
        return authVo;
    }

}
