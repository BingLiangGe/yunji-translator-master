package com.yunjivip.cloud.core.utils;

/**
 * redis key 格式化工具
 */
public final class RedisKeyFormatUtil {

    private static final String tablePrefix = "%s:table:%s";
    private static final String smsPrefix = "%s:sms:%s";
    private static final String smsPrefixExt = "%s:sms:%s:%s";
    private static final String securityPrefixExt="%s:security:%s:%s";

    public static final String tagBlackListKey = "ws_lock:data:tag_black_list";

    public static final String ipBlackListKey = "ws_lock:data:ip_black_list";

    private static final String blacklistPrefix = "%s:blacklist:%s";

    private static final String stringPrefix = "%s:string:%s";

    /**
     * redis table key 格式化
     *
     * @param serviceName
     * @param tableName
     * @return
     */
    public static String generateTableKey(String serviceName, String tableName) {
        return String.format(tablePrefix, serviceName, tableName);
    }

    /**
     * default lang Mapkey
     *
     * @param fromId
     * @param toId
     * @param region
     * @return
     */
    public static String generateMapKey(Long fromId, Long toId, String region) {
        return String.format("%s_%s_%s", region, fromId, toId);
    }

    /**
     * 表数据Mapkey
     *
     * @param fromId
     * @return
     */
    public static String genernateTableMapKey(String tableName, Long fromId) {
        return String.format("%s_%s", tableName, fromId);
    }

    /**
     * 区域权重mapkey
     *
     * @param tflag
     * @param transType
     * @param region
     * @return
     */
    public static String generateWeightMapKey(Long tflag, String transType, String region) {
        return String.format("%s_%s_%s", region, transType, tflag);
    }

    /**
     * 短信验证码key
     *
     * @param serviceName
     * @param mobile
     * @return
     */
    public static String generateSmsKey(String serviceName, String mobile) {
        return String.format(smsPrefix, serviceName, mobile);
    }

    /**
     * 短信验证码key
     *
     * @param serviceName
     * @param mobile
     * @return
     */
    public static String generateSmsKey(String serviceName, String mobile, String code) {
        return String.format(smsPrefixExt, serviceName, mobile, code);
    }

    /**
     * 安全码 key
     * @param serviceName
     * @param mobile
     * @param code
     * @return
     */
    public static String generateSecurityKey(String serviceName,String mobile,String code){
        return String.format(securityPrefixExt,serviceName,mobile,code);
    }

    /**
     * ws黑名单key
     *
     * @param serviceName
     * @param ip
     * @return
     */
    public static String generateBlackKey(String serviceName, String ip) {
        return String.format(blacklistPrefix, serviceName, ip);
    }


    /**
     * 翻译机
     *
     * @param serviceName
     * @param
     * @return
     */
    public static String generateStringKey(String serviceName, String key) {
        return String.format(stringPrefix, serviceName, key);
    }


}
