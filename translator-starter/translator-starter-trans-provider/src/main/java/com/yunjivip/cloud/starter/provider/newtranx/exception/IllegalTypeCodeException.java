package com.yunjivip.cloud.starter.provider.newtranx.exception;

import com.yunjivip.cloud.starter.provider.newtranx.constant.Constant;
import java.text.MessageFormat;
import lombok.Getter;

/**
 * IllegalTypeCodeException
 *
 * @author wangweibin
 * @date 2018/8/20
 */
@Getter
public class IllegalTypeCodeException extends RuntimeException {

    private Integer code;

    private String desc;

    protected IllegalTypeCodeException(Constant.ResultCode errorType) {
        this.code = errorType.getCode();
        this.desc = errorType.getDesc();
    }

    protected IllegalTypeCodeException(Constant.ResultCode errorType, Object... args) {
        this.code = errorType.getCode();
        this.desc = MessageFormat.format(errorType.getDesc(), args);
    }

    protected IllegalTypeCodeException(Constant.ResultCode errorType, String pattern, Object... args) {
        this.code = errorType.getCode();
        if (args != null && args.length > 0) {
            this.desc = MessageFormat.format(pattern, args);
        } else {
            this.desc = pattern;
        }
    }


    protected IllegalTypeCodeException(Throwable cause, Constant.ResultCode errorType) {
        super(cause);
        this.code = errorType.getCode();
        this.desc = errorType.getDesc();
    }

    protected IllegalTypeCodeException(Throwable cause, Constant.ResultCode errorType, Object... args) {
        super(cause);
        this.code = errorType.getCode();
        this.desc = MessageFormat.format(errorType.getDesc(), args);
    }

    protected IllegalTypeCodeException(Throwable cause, Constant.ResultCode errorType, String pattern, Object... args) {
        super(cause);
        this.code = errorType.getCode();
        if (args != null && args.length > 0) {
            this.desc = MessageFormat.format(pattern, args);
        } else {
            this.desc = pattern;
        }
    }
}
