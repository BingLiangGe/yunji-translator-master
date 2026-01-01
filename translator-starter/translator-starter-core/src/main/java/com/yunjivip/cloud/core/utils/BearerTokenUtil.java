package com.yunjivip.cloud.core.utils;

import cn.hutool.core.util.StrUtil;

/**
 * BearerTokenUtil
 * <p>
 * Created by mike on 2024/11/10
 */
public class BearerTokenUtil {

    private static final String BEARER_TOKEN_PREFIX = "Bearer ";

    public static String getToken(String bearerToken) {
        return StrUtil.subAfter(bearerToken, BEARER_TOKEN_PREFIX, true);
    }
}
