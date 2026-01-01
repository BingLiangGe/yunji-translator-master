package com.yunjivip.cloud.core.utils;

import org.apache.commons.lang3.StringUtils;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

/**
 * 加解密工具类
 *
 * @author: X-TAN
 * @date: 2021-05-07 21:18
 */
public class EncryptUtil extends HashKit {

    public static String salt() {
        int random = (int) (10 + (Math.random() * 10));
        // 随机长度
        return UUID.randomUUID().toString().replace("-", "").substring(random);
    }

    public static String encryptPassword(String password, String salt) {
        //加盐
        if (!StringUtils.isEmpty(salt)) {
            return sha256(password + salt);
        } else {
            return sha256(password);
        }
    }

    /**
     * 检查密码
     *
     * @param userPassword 密文，加盐后生成的字符串
     * @param userSalt     盐
     * @param password     原始密码字符串
     * @return
     */
    public static boolean checkPwd(String userPassword, String userSalt, String password) {

        if (userPassword == null) {
            return false;
        }

        if (userSalt == null) {
            return false;
        }
        return userPassword.equals(encryptPassword(password, userSalt));
    }

    public static String generateUcode(BigInteger id, String salt) {
        return md5(id + salt);
    }

    public static String signForRequest(Map<String, String> params, String secret) {
        String[] keys = params.keySet().toArray(new String[0]);
        Arrays.sort(keys);

        StringBuilder query = new StringBuilder();
        query.append(secret);
        for (String key : keys) {
            String value = params.get(key);
            if (StringUtils.isNoneBlank(key, value)) {
                query.append(key).append(value);
            }
        }
        query.append(secret);
        return HashKit.md5(query.toString()).toUpperCase();
    }
}