package com.yunjivip.cloud.gateway.token;

import lombok.extern.slf4j.Slf4j;

import java.nio.charset.Charset;

@Slf4j
public class TokenTools {

    public static byte[] encoder(String originToken){
        byte[] bytes = originToken.getBytes(Charset.forName("UTF-8"));
        return encodeSdk(bytes, bytes.length);
    }

    public static byte[] decoder(byte [] encodes, int type){
        return decodeSdk(encodes, encodes.length, type);
    }

    static {
        String os = System.getProperty("os.name");
        String lib = os.startsWith("Windows") ? "D:/lib/main_64.dll" : "/home/lib/libEnDeSDK.so";
        log.info("加载本地lib, path："+lib);
        System.load(lib);
    }

    public static native byte[] encodeSdk(byte[] buffer, int nDataSize);
    // 现在线上的，type为0就是新版的token，1是老版
    public static native byte[] decodeSdk(byte[] buffer, int nDataSize, int type);
    // 加了超时时间控制的版本，0不验证时间，大于0就是具体的过期时间，单位：秒
    //public static native byte[] decodeSdk(byte[] buffer, int nDataSize, int type, int timeout);
}
