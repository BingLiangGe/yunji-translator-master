package com.yunjivip.cloud.core.exceptions;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 自定义业务异常
 *
 * @author: X-TAN
 * @date: 2021-04-30 18:28
 */
@Getter
@Setter
@NoArgsConstructor
public class BusinessException extends RuntimeException implements Serializable {

    private Integer code;

    private String msg;

    /**
     * 标准回复
     *
     * @param status 返回状态
     */
    public BusinessException(ResponseStatus status) {
        super(status.reasonZh());
        this.code = status.value();
        this.msg = status.reasonZh();
    }

    /**
     * 自定义回复信息
     *
     * @param status  返回状态
     * @param message 返回详细信息
     */
    public BusinessException(ResponseStatus status, String message) {
        super(message);
        this.code = status.value();
        this.msg = message;
    }
}
