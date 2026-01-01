package com.yunjivip.cloud.starter.utils;

import com.yunjivip.cloud.core.constants.AuthConstants;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.utils.JWTUtil;

import javax.servlet.http.HttpServletRequest;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/30
 */
public class TokenUtils {

    public static ApiAuthEntity getAuthEntity(HttpServletRequest request){
        return ApiAuthEntity.builder()
                .userId(request.getHeader(AuthConstants.API_APP_USER_ID_HEADER))
                .appId(request.getHeader(AuthConstants.API_APP_ID_HEADER))
                .tag(request.getHeader(AuthConstants.API_APP_TAG_HEADER))
                .token(request.getHeader(AuthConstants.TOKEN))
                .ip(request.getHeader(AuthConstants.IP))
                .build();
    }
}
