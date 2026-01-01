package com.yunjivip.cloud.starter.web;

import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * 用户信息参数解析器
 *
 * @author: X-TAN
 * @date: 2021-05-05 19:05
 */
public class AuthInfoHandlerMethodArgumentResolver implements HandlerMethodArgumentResolver {

    /**
     * 如果参数上包含AuthInfo注解，则进行参数解析
     * @param parameter
     * @return
     */
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(ApiAuth.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        return ApiAuthEntity.builder()
                //.id(webRequest.getHeader(AuthConstants.API_USER_ID_HEADER))
                .build();
    }
}
