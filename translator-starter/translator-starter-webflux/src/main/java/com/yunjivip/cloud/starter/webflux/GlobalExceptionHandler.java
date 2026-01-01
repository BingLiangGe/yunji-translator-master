package com.yunjivip.cloud.starter.webflux;

import cn.hutool.core.exceptions.ExceptionUtil;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

/**
 * 全局异常拦截处理
 *
 * @author: X-TAN
 * @date: 2021-04-30 16:54
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 参数校验异常绑定返回
     *
     * @param exception 参数校验异常
     * @return 返回参数校验失败的描述信息
     */
    @ExceptionHandler({WebExchangeBindException.class})
    public Response<Void> handleBodyValidException(WebExchangeBindException exception) {
        FieldError fieldError = exception.getFieldErrors().get(0);
        String errorMessage = fieldError.getField() + " " + fieldError.getDefaultMessage();
        String message = ExceptionUtil.getRootCause(exception).getMessage();
        String interfaceAddress = message.substring(message.indexOf("com.yunjivip"), message.lastIndexOf("("));
        log.warn("\n参数异常：\n ⇢ 实体类名：{} \n ⇢ 返回信息：{} \n ⇢ 接口地址：{}",
                exception.getObjectName(),
                errorMessage,
                interfaceAddress
        );
        return Response.fail(ResponseStatus.BAD_REQUEST, errorMessage);
    }


    /**
     * 全局异常捕获返回
     *
     * @param e 全局异常
     * @return 返回异常转换结果
     */
    @ExceptionHandler(value = Exception.class)
    public Response<Void> defaultErrorHandler(Exception e) {
        log.error("出现异常：", e);
        Throwable cause = ExceptionUtil.getRootCause(e);
        if (cause instanceof BusinessException) {
            BusinessException be = (BusinessException) e;
            return Response.fail(be.getCode(), be.getMsg());
        }
        if (cause instanceof ServerWebInputException) {
            return Response.fail(ResponseStatus.BAD_REQUEST, "请传入请求参数！");
        }
        return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
    }
}
