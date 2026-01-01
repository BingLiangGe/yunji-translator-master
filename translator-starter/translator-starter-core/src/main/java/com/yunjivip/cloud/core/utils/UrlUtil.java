package com.yunjivip.cloud.core.utils;

import java.io.UnsupportedEncodingException;

/**
 * @Description: url转码、解码
 * @Author: PX
 * @Date: 2021/9/24 19:35
 */
public class UrlUtil {
    private final static String ENCODE = "UTF-8";
    /**
     * URL 解码
     *
     * @return String
     * @author Px
     * @date 2015-3-17 下午04:09:51
     */
    public static String getURLDecoderString(String str) {
        String result = "";
        if (null == str) {
            return "";
        }
        try {
            result = java.net.URLDecoder.decode(str, ENCODE);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return result;
    }
    /**
     * URL 转码
     *
     * @return String
     * @author Px
     * @date 2015-3-17 下午04:10:28
     */
    public static String getURLEncoderString(String str) {
        String result = "";
        if (null == str) {
            return "";
        }
        try {
            result = java.net.URLEncoder.encode(str, ENCODE);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return result;
    }

    /*public static void main(String[] args) {
        System.out.println(getURLDecoderString("https://yunji-speech.oss-cn-shenzhen.aliyuncs.com/cloud/simultaneous-interpreting/uFJmuapSpebs1bfreuSy9UhepGzULrfs/18500041492/2021-08-27%2010%3A58%3A53.xml"));
        System.out.println(getURLDecoderString("https://yunji-speech.oss-cn-shenzhen.aliyuncs.com/cloud/simultaneous-interpreting/uFJmuapSpebs1bfreuSy9UhepGzULrfs/18500041492/900474221.ogg"));
    }*/
}
