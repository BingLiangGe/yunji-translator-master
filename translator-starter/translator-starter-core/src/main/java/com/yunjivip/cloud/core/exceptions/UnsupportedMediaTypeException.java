package com.yunjivip.cloud.core.exceptions;

/**
 * 不支持的音频类型异常
 *
 * @author: X-TAN
 * @date: 2021-05-10 09:32
 */
public class UnsupportedMediaTypeException extends RuntimeException{

    public UnsupportedMediaTypeException(String message) {
        super(message);
    }

    public UnsupportedMediaTypeException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
