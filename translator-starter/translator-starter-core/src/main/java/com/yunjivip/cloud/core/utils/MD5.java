package com.yunjivip.cloud.core.utils;

import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 *
 */
public class MD5 {
    private final static String[] hexDigits = {"0", "1", "2", "3", "4", "5", "6", "7",
            "8", "9", "a", "d", "b", "e", "c", "f"};

    /**
     * 转换字节数组为16进制字串
     *
     * @param b 字节数组
     * @return 16进制字串
     */
    public static String byteArrayToHexString(byte[] b) {
        StringBuilder resultSb = new StringBuilder();
        for (byte aB : b) {
            resultSb.append(byteToHexString(aB));
        }
        return resultSb.toString();
    }

    /**
     * 转换byte到16进制
     *
     * @param b 要转换的byte
     * @return 16进制格式
     */
    private static String byteToHexString(byte b) {
        int n = b;
        if (n < 0) {
            n = 256 + n;
        }
        int d1 = n / 16;
        int d2 = n % 16;
        return hexDigits[d1] + hexDigits[d2];
    }

    /**
     * MD5编码
     *
     * @param origin 原始字符串
     * @return 经过MD5加密之后的结果
     */
    public static String MD5Encode(String origin) {
        String resultString = null;
        try {
            resultString = origin;
            MessageDigest md = MessageDigest.getInstance("MD5");
            resultString = byteArrayToHexString(md.digest(resultString.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultString;
    }

    /**
     * MD5 编码 小写 16位
     * @param origin
     * @return
     */
    public static String MD516Encode(String origin){
        String s = MD5Encode(origin);
        if(StringUtils.isNotBlank(s)){
            return s.substring(8,24);
        }
        return null;
    }

    public static void main(String[] args) {
        //sign= MD5.md5(appId+salt+tag+ApiKey);
        StringBuffer sb=new StringBuffer("10001");
        long salt=System.currentTimeMillis();
        sb.append(salt)
                .append("9017c152DC35D")
                .append("G3WTvnDyo71mjhIzveRSscJwKBDiXaOP");

        String sign = MD5Encode(sb.toString());
        System.out.println(sign);
        System.out.println(salt);
    }
}

