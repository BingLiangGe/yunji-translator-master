package com.yunjivip.cloud.core.exceptions;

/**
 * 自定义业务异常
 *
 * @author: X-TAN
 * @date: 2021-04-30 18:28
 */
public class InnerException extends RuntimeException {

    public InnerException(String message) {
        super(message);
    }

    public InnerException(String message, Throwable throwable) {
        super(message, throwable);
    }

}
