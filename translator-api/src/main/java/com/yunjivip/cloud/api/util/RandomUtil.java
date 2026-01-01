package com.yunjivip.cloud.api.util;


/**
 * @author John
 * @since 2021/9/25 11:20
 */
public class RandomUtil {
    /**
     * 生成自定义的位数
     * @param bit
     * @return
     */
    public static String getRandom(int bit){
        int rs = (int) ((Math.random() * 9 + 1) * Math.pow(10, bit - 1));
        return  String.valueOf(rs);
    }
}
