package com.yunjivip.cloud.core.enums;

import lombok.Getter;

/**
 * 录音转写状态枚举
 *
 * @author: zsl
 * @date: 2021-07-19
 */
public enum AsyncTransferStatusEnum {

    /**
     * 失败
     */
    FAIL(-1),

    /**
     * 初始化
     */
    INIT(0),

    /**
     * 转写中
     */
    DOING(3),

    /**
     * 成功
     */
    SUCCESS(1);

    @Getter
    private final Integer status;

    AsyncTransferStatusEnum(Integer status) {
        this.status = status;
    }
}
