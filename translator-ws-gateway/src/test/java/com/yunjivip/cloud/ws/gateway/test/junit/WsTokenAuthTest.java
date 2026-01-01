package com.yunjivip.cloud.ws.gateway.test.junit;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import com.yunjivip.cloud.core.utils.MD5;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.gateway.token.TokenTools;
import com.yunjivip.cloud.ws.gateway.WsGatewayApplication;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;

@SpringBootTest(classes = WsGatewayApplication.class,
        properties = {
                "spring.main.allow-bean-definition-overriding=true",
                "spring.profiles.active=test"
        }
)
public class WsTokenAuthTest {

    public static void main(String[] args) {
        String appId = "10004";
        String apiKey = "Bm2hgkBEeJ9iKsbO11UaM16592gRYUmi";
        String deviceTag = "021234092195";
        StringBuilder sb = new StringBuilder(appId);
        String salt = System.currentTimeMillis() + "";
        sb.append(salt).append(deviceTag).append(apiKey);
        JSONObject obj = new JSONObject();
        obj.put("appId", appId);
        obj.put("salt", salt);
        obj.put("tag", deviceTag);
        obj.put("sign", MD5.MD5Encode(sb.toString()));
        String execute = OkUtil.instance("https://test.transadmin.szyunjizn.top/auth/sdk/sign").method(HttpMethod.POST).jsonPost(obj).execute();
//        String execute = OkUtil.instance("https://aispeak.szyunjizn.cn/auth/sdk/sign").method(HttpMethod.POST).jsonPost(obj).execute();
        JSONObject jsonObject = JSON.parseObject(execute);
        JSONObject data = jsonObject.getJSONObject("data");
        JSONObject funcToken = data.getJSONObject("funcToken");
        String token = funcToken.getString("token");
        System.out.println(token);
    }

}
