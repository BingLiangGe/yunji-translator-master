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
public class TokenNewTest {

    public static void main(String[] args) {
        String execute = OkUtil.instance("http://test.transadmin.szyunjizn.top/auth/sdk/sign")
                .method(HttpMethod.POST)
                .params("appId", "10004")
                .params("salt", "1704190647643")
                .params("sign", "4dfc83ce59f3817dbe9a1767bf200c76")
                .params("tag", "999")
                .jsonPost()
                .execute();
        JSONObject jsonObject1 = JSON.parseObject(execute);
        System.out.println(jsonObject1);
        System.out.println(jsonObject1.getJSONObject("data").getJSONObject("funcToken").getString("token"));
    }
}
