package com.yunjivip.cloud.core.utils;

/**
 * 密码加密与校验工具
 *
 * @author: X-TAN
 * @date: 2021-05-07 21:10
 */
public class PasswordEncoder {

    public static String encode(CharSequence charSequence, String salt) {
        return EncryptUtil.encryptPassword((String) charSequence, salt);
    }

    public static boolean matches(CharSequence charSequence, String s, String salt) {
        return EncryptUtil.checkPwd(s, salt, (String) charSequence);
    }
}
