package com.yunjivip.cloud.core.constants;

/**
 * 鉴权服务常量类
 *
 * @author: X-TAN
 * @date: 2021-05-01 00:13
 */
public interface AuthConstants {

    /**
     * 请求中携带的app业务id
     */
    String API_APP_BIZ_ID_HEADER = "X-API-APP-BIZ-ID";

    /**
     * 请求头中携带的使用者唯一标识
     */
    String API_APP_TAG_HEADER = "X-API-APP-TAG";
    /**
     * 请求头携带的APPID
     */
    String API_APP_ID_HEADER="X-API-APP_ID";

    /**
     * 用户ID
     */
    String API_APP_USER_ID_HEADER="X-API-USER-ID";

    /**
     * 渠道ID
     */
    String API_APP_REGION_ID_HEADER="X-API-REGION-ID";

    /**
     * ip地址
     */
    String IP = "X-IP";

    /**
     * token
     */
    String TOKEN = "X-TOKEN";

    /**
     * version
     */
    String VERSION="X-VERSION";
}
