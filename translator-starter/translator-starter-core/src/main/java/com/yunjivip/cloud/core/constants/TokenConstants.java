package com.yunjivip.cloud.core.constants;

import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO 默认token 过期时间
 * @date 2021/8/26
 */
public interface TokenConstants {

    long DEFAULT_LOGIN_EXPIRE=7;
    long DEFAULT_REFRESH_TOKEN_EXPIRE=30;

    TimeUnit DEFAULT_LOGIN_TIME_UNIT=TimeUnit.DAYS;


}
