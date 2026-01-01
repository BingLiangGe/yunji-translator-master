package com.yunjivip.cloud.core.utils;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import org.apache.commons.lang3.StringUtils;

/**
 * 判断工具类
 *
 * @author: X-TAN
 * @date: 2021-05-10 20:38
 */
public class Assert {

    public static void check(boolean flag, ResponseStatus status, String message) throws BusinessException {
        if (flag) {
            if (StringUtils.isBlank(message)) throw new BusinessException(status);
            else throw new BusinessException(status, message);
        }
    }

    public static void check(boolean flag, ResponseStatus status) {
        check(flag, status, null);
    }

}
