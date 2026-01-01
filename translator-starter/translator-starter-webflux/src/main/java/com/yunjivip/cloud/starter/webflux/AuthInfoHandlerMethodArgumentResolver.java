package com.yunjivip.cloud.starter.webflux;

import cn.hutool.core.convert.Convert;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.constants.AuthConstants;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.reactive.BindingContext;
import org.springframework.web.reactive.result.method.HandlerMethodArgumentResolver;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 用户信息参数解析器
 *
 * @author: X-TAN
 * @date: 2021-05-05 19:05
 */
public class AuthInfoHandlerMethodArgumentResolver implements HandlerMethodArgumentResolver {

    /**
     * 如果参数上包含AuthInfo注解，则进行参数解析
     *
     * @param parameter
     * @return
     */
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(ApiAuth.class);
    }

    @Override
    public Mono<Object> resolveArgument(MethodParameter parameter, BindingContext bindingContext, ServerWebExchange exchange) {
        ServerHttpRequest request = exchange.getRequest();
        HttpHeaders headers = request.getHeaders();
        return Mono.just(ApiAuthEntity.builder()
//                .appBizId(headers.getFirst(AuthConstants.API_APP_BIZ_ID_HEADER))
                .appId(headers.getFirst(AuthConstants.API_APP_ID_HEADER))
                .userId(headers.getFirst(AuthConstants.API_APP_USER_ID_HEADER))
                .regionId(Convert.toInt(headers.getFirst(AuthConstants.API_APP_REGION_ID_HEADER)))
                .tag(headers.getFirst(AuthConstants.API_APP_TAG_HEADER))
                .ip(headers.getFirst(AuthConstants.IP))
                .token(headers.getFirst(AuthConstants.TOKEN))
                .build()
        );
    }
}
