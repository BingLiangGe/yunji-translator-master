package com.yunjivip.cloud.admin.auth;

import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class MicrosoftAuthService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final int minutes = 10;

    /**
     * @Author ethon
     * @Description 获取微软toekn，8分钟刷新一次
     * @Date 2023/10/9  6:12 PM
     **/
    public String getToken() {
        String aecretKey = MicrosoftProperty.randomSpeechSecretKey.get();
        String key = RedisPrefixKey.MICROSOFT_AUTH_TOKEN + ":" + aecretKey;
        String token = redisTemplate.opsForValue().get(key);
        if (StringUtils.isEmpty(token)) {
            token = accessToken(aecretKey);
        }
        if (StringUtils.isNotBlank(token)) {
            redisTemplate.opsForValue().set(key, token, minutes - 2, TimeUnit.MINUTES);
            log.info("获取微软toekn，8分钟刷新一次:{},{}", aecretKey, token);
        }
        return accessToken(aecretKey);
    }

    /**
     * @Author ethon
     * @Description 获取token
     * @Date 2023/10/9  4:34 PM
     **/
    public String accessToken(String subscriptionKey) {
        return OkUtil.instance(MicrosoftProperty.authHost).method(HttpMethod.POST).header("Ocp-Apim-Subscription-Key", subscriptionKey).header("Content-type", "application/x-www-form-urlencoded").header("Content-Length", "0").execute();
    }
}
