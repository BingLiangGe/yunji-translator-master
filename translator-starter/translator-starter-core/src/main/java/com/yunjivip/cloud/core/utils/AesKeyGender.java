package com.yunjivip.cloud.core.utils;


import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AES秘钥组生成工具
 *
 * @author: X-TAN
 * @date: 2021-05-07 21:17
 */
public class AesKeyGender {

    private static final String[] DICTIONARY = new String[]{
            "1", "2", "3", "4", "5", "6", "7", "8", "9", "a",
            "b", "c", "d", "e", "f", "g", "h", "i", "j", "k",
            "l", "m", "n", "o", "p", "q", "r", "s", "t", "u",
            "v", "w", "x", "y", "z",
            "A", "B", "C", "D", "E", "F", "G", "H", "I", "J",
            "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T",
            "U", "V", "W", "X", "Y", "Z"
//            "_", "-", "/", "!", "@", "#", "$", "%", "^", "&",
//            "*", "+", "=", ".", ",", "?", "<", ">", "~"
    };

    private static final String ERROR_CHAR = "�";

    /**
     * 秘钥长度
     */
    private static final int LENGTH = 32;

    /**
     * @return
     */
    public static String check(String str, List<JSONObject> aesGroup) throws IllegalAccessException {
        Random random = new Random();
        try {
            do {
                int size = aesGroup.size();
                int index = size > 1 ? random.nextInt(size - 1) : 0;
                JSONObject aes = aesGroup.remove(index);
                String s = AesUtil.decryptCbcMode(str, aes.getString("key"), aes.getString("iv"));
                if (StringUtils.isNotBlank(s) && !s.contains(ERROR_CHAR)) return s;
            } while (aesGroup.size() != 0);
            throw new IllegalAccessException("解密失败");
        } catch (Exception e) {
            throw new IllegalAccessException("解密失败");
        }
    }

    /**
     * @return
     */
    public static List<JSONObject> make(int groupLength) {
        List<JSONObject> list = new ArrayList<>();
        for (int i = 0; i < groupLength; i++) list.add(makeLocationGroup());
        return list;
    }

    /**
     * 生成秘钥
     *
     * @return
     */
    public static String genderKey(int len) {
        StringBuilder stringBuilder = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < len; i++) stringBuilder.append(DICTIONARY[random.nextInt(DICTIONARY.length - 1)]);
        return stringBuilder.toString();
    }

    /**
     * 生成一次取位数组值
     *
     * @return
     */
    private static JSONObject makeLocationGroup() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("key", genderKey(LENGTH));
        jsonObject.put("iv", genderKey(LENGTH));
        return jsonObject;
    }

    public static void main(String[] args) {
        System.out.println(makeLocationGroup());
    }

}
