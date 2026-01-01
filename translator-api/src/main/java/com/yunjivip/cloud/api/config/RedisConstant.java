package com.yunjivip.cloud.api.config;

/**
 * @author John
 * @since 2021/9/28 17:43
 */
public class RedisConstant {

    public static String shareKey(String key){
        return  "share_key:"+key;
    }
}
