package com.yunjivip.cloud.starter.provider.newtranx.exception;

/**
 * 410 Gone,
 * <p>
 * 被请求的资源在服务器上已经不再可用，而且没有任何已知的转发地址。这样的状况应当被认为是永久性的。
 *
 * @author wangweibin
 * @create 2019-05-05 11:13 AM
 **/
public class GoneException extends RuntimeException {

    public GoneException(String message) {
        super(message);
    }
}
