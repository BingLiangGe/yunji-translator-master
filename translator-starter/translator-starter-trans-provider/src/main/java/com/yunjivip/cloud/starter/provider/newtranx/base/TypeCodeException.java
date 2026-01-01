package com.yunjivip.cloud.starter.provider.newtranx.base;

import java.text.MessageFormat;
import lombok.Getter;

/**
 * TypeCodeException
 *
 */
@Getter
public class TypeCodeException extends RuntimeException {

    private Integer code;

    private String desc;

    protected TypeCodeException(Constant.ResultCode errorType) {
        this.code = errorType.getCode();
        this.desc = errorType.getDesc();
    }

    protected TypeCodeException(Constant.ResultCode errorType, Object... args) {
        this.code = errorType.getCode();
        this.desc = MessageFormat.format(errorType.getDesc(), args);
    }

    protected TypeCodeException(Constant.ResultCode errorType, String pattern, Object... args) {
        this.code = errorType.getCode();
        if (args != null && args.length > 0) {
            this.desc = MessageFormat.format(pattern, args);
        } else {
            this.desc = pattern;
        }
    }

    protected TypeCodeException(Throwable cause, Constant.ResultCode errorType) {
        super(cause);
        this.code = errorType.getCode();
        this.desc = errorType.getDesc();
    }

    protected TypeCodeException(Throwable cause, Constant.ResultCode errorType, Object... args) {
        super(cause);
        this.code = errorType.getCode();
        this.desc = MessageFormat.format(errorType.getDesc(), args);
    }

    protected TypeCodeException(Throwable cause, Constant.ResultCode errorType, String pattern, Object... args) {
        super(cause);
        this.code = errorType.getCode();
        if (args != null && args.length > 0) {
            this.desc = MessageFormat.format(pattern, args);
        } else {
            this.desc = pattern;
        }
    }
}
