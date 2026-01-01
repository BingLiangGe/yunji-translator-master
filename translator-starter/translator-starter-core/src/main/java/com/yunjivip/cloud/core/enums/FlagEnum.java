package com.yunjivip.cloud.core.enums;

import com.yunjivip.cloud.core.exceptions.BusinessException;

/**
 * ASR操作步骤
 *
 * @author: X-TAN
 * @date: 2021-05-10 19:43
 */
public enum FlagEnum {

    /**
     * 开始ASR
     */
    START,

    /**
     * 音频传输中
     */
    DOING,

    /**
     * 结束ASR
     */
    END,

    /**
     * 切片结束
     */
    VEND;

    public static FlagEnum getFlag(String flag) {
        for (FlagEnum item : FlagEnum.values()) {
            if (item.name().equalsIgnoreCase(flag)) {
                return item;
            }
        }
        throw new BusinessException(ResponseStatus.FORBIDDEN, "错误的flag：" + flag);
    }
}
