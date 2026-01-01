package com.yunjivip.cloud.admin.auth;

import com.yunjivip.cloud.admin.property.BaiDuProperty;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Optional;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class BaiduAuthService {

    private final int day = 15;
    @Autowired
    private BaiDuProperty baiduProperty;
    @Autowired
    private BaiduServer baiduServer;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @PostConstruct
    public void initToken() {
        getToken();
    }

    public String getToken() {
        return Optional.ofNullable(redisTemplate.opsForValue().get(RedisPrefixKey.BAIDU_AUTH_TOKEN)).orElseGet(() -> {
            String token = baiduServer.token(baiduProperty.getAuthHost(), baiduProperty.getApiKey(), baiduProperty.getSecretKey());
            if (StringUtils.isNotBlank(token)) {
                redisTemplate.opsForValue().set(RedisPrefixKey.BAIDU_AUTH_TOKEN, token, day - 1, TimeUnit.DAYS);
                log.info("[百度] -> 定时获取token：{}", token);
            }
            return token;
        });
    }
}
