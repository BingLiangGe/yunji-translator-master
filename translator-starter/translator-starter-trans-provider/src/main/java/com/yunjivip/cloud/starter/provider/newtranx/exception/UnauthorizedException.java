package com.yunjivip.cloud.starter.provider.newtranx.exception;

/**
 * 未授权错误
 *
 * @author wangweibin
 * @date 2018/1/4
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }

    public UnauthorizedException(Throwable cause) {
        super(cause);
    }

}

