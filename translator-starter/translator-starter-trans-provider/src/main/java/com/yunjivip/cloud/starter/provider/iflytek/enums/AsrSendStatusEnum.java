package com.yunjivip.cloud.starter.provider.iflytek.enums;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/7/15 18:15
 */

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AsrSendStatusEnum {

    FIRST(0),

    MID(1),

    END(2);

    private final Integer status;

}