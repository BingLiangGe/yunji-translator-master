package com.yunjivip.cloud.core.utils;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/28
 */
public class DingTalkUtils {


    /**
     * 获取 钉钉签名
     * @param timestamp
     * @param secretKey
     * @return
     */
    public static String generateSign(long timestamp,String secretKey) throws Exception {
        String strToSign=timestamp+"\n"+secretKey;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
        byte[] bytes = mac.doFinal(strToSign.getBytes(StandardCharsets.UTF_8));
        String sign = URLEncoder.encode(new String(Base64.getEncoder().encode(bytes)), "utf-8");
        return sign;
    }

    /**
     * 构建 webHook 地址
     * @param timestamp
     * @param sign
     * @param webHook
     * @return
     */
    public static String generateWebHook(long timestamp,String sign,String webHook){
        StringBuilder sb=new StringBuilder(webHook);
        sb.append("&timestamp=").append(timestamp).append("&sign=").append(sign);
        return sb.toString();
    }
    /**
     * 发送钉钉通知
     * @param webHook
     * @param content
     */
    public static void sendNotify(String webHook, JSONObject content){
        OkUtil.instance(webHook)
                .method(HttpMethod.POST)
                .contentType("application/json")
                .jsonPost(content).execute();
    }
}
