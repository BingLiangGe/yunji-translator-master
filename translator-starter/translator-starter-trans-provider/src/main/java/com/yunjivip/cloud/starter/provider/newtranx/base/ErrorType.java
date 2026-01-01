package com.yunjivip.cloud.starter.provider.newtranx.base;

public enum ErrorType {
    TypeCode {
        public RuntimeException format(Constant.ResultCode resultCode) {
            return new TypeCodeException(resultCode);
        }

        public RuntimeException format(Constant.ResultCode resultCode, Object... args) {
            return new TypeCodeException(resultCode, args);
        }

        public RuntimeException format(Constant.ResultCode resultCode, String pattern, Object... args) {
            return new TypeCodeException(resultCode, pattern, args);
        }

        public RuntimeException format(Throwable cause, Constant.ResultCode resultCode) {
            return new TypeCodeException(cause, resultCode);
        }

        public RuntimeException format(Throwable cause, Constant.ResultCode resultCode, Object... args) {
            return new TypeCodeException(cause, resultCode, args);
        }

        public RuntimeException format(Throwable cause, Constant.ResultCode resultCode, String pattern, Object... args) {
            return new TypeCodeException(cause, resultCode, pattern, args);
        }
    },

    IllegalType { // 参数校验错误

        public RuntimeException format(Constant.ResultCode resultCode) {
            return new IllegalTypeCodeException(resultCode);
        }

        public RuntimeException format(Constant.ResultCode resultCode, Object... args) {
            return new IllegalTypeCodeException(resultCode, args);
        }

        public RuntimeException format(Constant.ResultCode resultCode, String pattern, Object... args) {
            return new IllegalTypeCodeException(resultCode, pattern, args);
        }

        public RuntimeException format(Throwable cause, Constant.ResultCode resultCode) {
            return new IllegalTypeCodeException(cause, resultCode);
        }

        public RuntimeException format(Throwable cause, Constant.ResultCode resultCode, Object... args) {
            return new IllegalTypeCodeException(cause, resultCode, args);
        }

        public RuntimeException format(Throwable cause, Constant.ResultCode resultCode, String pattern, Object... args) {
            return new IllegalTypeCodeException(cause, resultCode, pattern, args);
        }
    };

    public static UnauthorizedException UNAUTHORIZED(String message) {
        return new UnauthorizedException(message);
    }

    public static GoneException GONE(String message) {
        return new GoneException(message);
    }

    public RuntimeException format(Constant.ResultCode resultCode) {
        throw new AbstractMethodError();
    }

    public RuntimeException format(Constant.ResultCode resultCode, Object... args) {
        throw new AbstractMethodError();
    }

    public RuntimeException format(Constant.ResultCode resultCode, String pattern, Object... args) {
        throw new AbstractMethodError();
    }

    public RuntimeException format(Throwable cause, Constant.ResultCode resultCode) {
        throw new AbstractMethodError();
    }

    public RuntimeException format(Throwable cause, Constant.ResultCode resultCode, Object... args) {
        throw new AbstractMethodError();
    }

    public RuntimeException format(Throwable cause, Constant.ResultCode resultCode, String pattern, Object... args) {
        throw new AbstractMethodError();
    }
}
