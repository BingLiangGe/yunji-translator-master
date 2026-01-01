package com.yunjivip.cloud.starter.webflux.utils;

import com.yunjivip.cloud.core.constants.AuthConstants;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/30
 */
public class TokenUtils {

    public static ApiAuthEntity getAuthEntity(ServerHttpRequest request){
        HttpHeaders headers = request.getHeaders();
        return ApiAuthEntity.builder()
                .userId(headers.getFirst(AuthConstants.API_APP_USER_ID_HEADER))
                .appId(headers.getFirst(AuthConstants.API_APP_ID_HEADER))
                .tag(headers.getFirst(AuthConstants.API_APP_TAG_HEADER))
                .token(headers.getFirst(AuthConstants.TOKEN))
                .ip(headers.getFirst(AuthConstants.IP))
                .build();
    }
}
