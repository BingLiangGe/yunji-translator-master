package com.yunjivip.cloud.api.util;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @author John
 * @since 2021/9/26 15:26
 */
public class ZipToUrlUtil {

    public static String readData(String netUrl, int in) {
        return null;
    }

    public static String readData(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        //设置超时间为3秒
        conn.setConnectTimeout(3 * 1000);
        //得到输入流
        InputStream inputStream = conn.getInputStream();

        ZipInputStream zin = new ZipInputStream(inputStream, StandardCharsets.UTF_8);
        ZipEntry ze = zin.getNextEntry();
        int index = urlStr.lastIndexOf("/");
        String substring = urlStr.substring(0, index);
        return substring+"/"+ze.getName();
    }

    public static void main(String[] args) throws IOException {
        String url = "http://yunji-speech.oss-cn-shenzhen.aliyuncs.com/recording-to-text/voice/1632635186517.zip";
        System.out.println(readData(url));
    }
}
