package com.yunjivip.cloud.core.constants;

import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;

/**
 * 缓存redisKey工具类
 *
 * @author: X-TAN
 * @date: 2021-05-11 18:03
 */
public class RedisPrefixKey {

    /**
     * 百度tokenKey
     */
    public static final  String BAIDU_AUTH_TOKEN = "outreach:auth:baidu";

    /**
     * 微软tokenKey
     */
    public static final  String MICROSOFT_AUTH_TOKEN = "outreach:auth:microsoft";


    /*---------------------------------用户相关--------------------------------*/
    /**
     * 用户登录tokenKey
     */
    public static final  String USER_LOGIN_AUTH_TOKEN= "cloud:user:auth:token";

    /**
     * 用户登录验证码
     */
    public static final  String USER_LOGIN_VERIFY_CODE="cloud:user:verifyCode";
    /**
     * APP认证TokenKey
     */
    public static final  String APP_AUTH_TOKEN="cloud:app:auth:token";
    /**
     * APP认证刷新TokenKey
     */
    public static final  String APP_AUTH_REFRESH_TOKEN="cloud:app:auth:refresh_token";
    /**
     * APP认证Token相关信息缓存
     */
    public static final  String APP_AUTH_TOKEN_INFO="cloud:app:auth:token_info";
    /**
     * APP ws在线记录
     */
    public static final  String APP_WS_ONLINE="cloud:app:ws:online";

    /**
     * 录音转写缓存token
     */
    public static final  String RECORDING_TO_TEXT_TOKEN="recording:to:text";

    /**
     * 系统角色 redisKey
     */
    public static final  String SYSTEM_ROLE="cloud:system:role";

    /**
     * 所有
     */
    public static final  String SYSTEM_ROLE_ALL_FIELD="all";
    /**
     * 默认
     */
    public static final  String SYSTEM_ROLE_DEFAULT_FIELD="default";
    /**
     * 三方语言支持redisKey
     *
     * @param mode
     * @param translator
     * @return
     */
    public static String channelsLanguageMapKey(TranslationModeEnum mode, TranslatorNameEnum translator) {
        return String.format("translation:language:channels:%s:%s", mode.name(), translator.name());
    }

    public static String channelsWeightMapKey(TranslationModeEnum mode) {
        return String.format("translation:channels:weight:%s", mode.name());
    }

    public static String channelsRegionMapKey(Integer regionId,Integer deviceTypeId){
        return String.format("translation:region:channels:config:%d:%d",regionId,deviceTypeId);
    }

    /**
     * 通道信息key
     */
    public static final String CHANNELS_INFO = "translation:channels:base:channelsInfo";

    /**
     * ocr Key
     */
    public static final String TRANS_OCR_INFO="translation:ocr:info";

    /**
     * 文档翻译消息重试次数KEY
     */
    public static final String TRANS_DOC_MESSAGE_RETRY="translation:doc:message:retry";

    /**
     * 录音转写定时任务 token key
     */
    public static final String ASYNC_TRANS_SCHEDULING_TOKEN_KEY="translation:transfer:scheduling";
}
