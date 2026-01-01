package com.yunjivip.cloud.starter.web;

import cn.hutool.core.exceptions.ExceptionUtil;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.exceptions.ChannelException;
import com.yunjivip.cloud.core.model.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestContextHolder;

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
    @ExceptionHandler({MethodArgumentNotValidException.class})
    public Response<Void> handleBodyValidException(MethodArgumentNotValidException exception) {
        String message = exception.getMessage();
        String interfaceAddress = message.substring(message.indexOf(">") + 2, message.lastIndexOf("("));
        String paramEntity = message.substring(message.indexOf("(") + 1, message.lastIndexOf(")"));
        String errorMessage = exception.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        log.warn("\n参数异常：\n ⇢ 实体类名：{} \n ⇢ 返回信息：{} \n ⇢ 接口地址：{}",
                paramEntity,
                errorMessage,
                interfaceAddress
        );
        return Response.fail(ResponseStatus.BAD_REQUEST);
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
        if (cause instanceof HttpMessageNotReadableException) {
            return Response.fail(ResponseStatus.BAD_REQUEST, "请传入请求参数！");
        }
        if (cause instanceof HttpRequestMethodNotSupportedException) {
            return Response.fail(ResponseStatus.BAD_REQUEST, "请求方式不正确！");
        }
        return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * 翻译通道异常处理
     * @param exception
     */
    @ExceptionHandler(value = ChannelException.class)
    public void channelExceptionHandler(ChannelException exception){

    }
}
