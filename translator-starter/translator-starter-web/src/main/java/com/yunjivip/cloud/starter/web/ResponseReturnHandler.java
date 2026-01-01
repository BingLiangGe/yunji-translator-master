package com.yunjivip.cloud.starter.web;

import com.yunjivip.cloud.core.model.Response;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 返回结果包装
 *
 * @author: X-TAN
 * @date: 2021-04-30 16:55
 */
@RestControllerAdvice
public class ResponseReturnHandler implements ResponseBodyAdvice<Object> {

    /**
     * 判断未出现异常时，是否需要执行 beforeBodyWrite（默认为true）
     * 可以自己定义注解，使用注解标记的方法可以调用beforeBodyWrite，未使用注解的不支持。可以在这个supports里面进行判断
     */
    @Override
    public boolean supports(@Nullable MethodParameter returnType, @Nullable Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    /**
     * 包装返回结果
     */
    @Override
    public Object beforeBodyWrite(Object body, @Nullable MethodParameter returnType, @Nullable MediaType selectedContentType, @Nullable Class<? extends HttpMessageConverter<?>> selectedConverterType, @Nullable ServerHttpRequest request, @Nullable ServerHttpResponse response) {
        // 防止结果集重包裹
        if (selectedContentType == MediaType.APPLICATION_JSON) {
            return body instanceof Response ? body : Response.ok(body);
        }
        return body;
    }
}
