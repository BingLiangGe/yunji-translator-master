package com.yunjivip.cloud.ws.gateway.test;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.AesUtil;
import com.yunjivip.cloud.core.utils.MD5Utils;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;

/**
 * 测试获取token
 */
public class TokenOldTest {

    public static void main(String[] args) {
        //用户id
        String vspBizId = "327166716511518720";
        //app业务id
        String appBizId = "uFJmuapSpebs1bfreuSy9UhepGzULrfs";
        //aes秘钥
        String appKey = "QfdXkTqvbyofCOLe";
        //aes偏移量
        String appSecretKey = "MyUQ1ytjsc9Pzb8p";

        long time = System.currentTimeMillis();
        JSONObject jsonObject = new JSONObject();
        //使用md5生成签名
        jsonObject.put("sign", MD5Utils.MD5Encode(String.format("%s-%d", vspBizId, time)));
        jsonObject.put("tag", "2abce5aed32d");
        jsonObject.put("time", time);
        //生成密文
        String dataStr = AesUtil.encryptCbcMode(jsonObject.toJSONString(), appKey, appSecretKey);
        String execute = OkUtil.instance("http://test.transadmin.szyunjizn.top/api/ws/token")
//        String execute = OkUtil.instance("http://test.transadmin.szyunjizn.top/api/ws/token")
//        String execute = OkUtil.instance("http://47.107.105.182:7000/api/ws/token")
//        String execute=OkUtil.instance("http://translation.yunjivip.cn/api/ws/token")
                .method(HttpMethod.POST)
                .params("appBizId", appBizId)
                .params("dataStr", dataStr)
                .jsonPost()
                .execute();
        JSONObject jsonObject1 = JSON.parseObject(execute);
        System.out.println(jsonObject1);
        System.out.println(jsonObject1.getJSONObject("data").getString("token"));
    }
}
