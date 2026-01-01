package com.yunjivip.cloud.ws.gateway.controller;

import cn.hutool.core.util.StrUtil;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.loadbalance.KeyLoadBalancer;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCaches;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/speechCheck")
    public Response<String> speechCheck() {
        try {
            Class.forName("com.microsoft.cognitiveservices.speech.translation.SpeechTranslationConfig");
            return Response.ok("加载微软 speechsdk 成功");
        } catch (Throwable e) {
            log.error("加载微软 speechsdk 异常", e);
            return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR, "加载微软 speechsdk 异常");
        }
    }

    @GetMapping("/microsoftKeyUsages")
    public Map<String, ?> getMicrosoftKeyUsages() {
        KeyLoadBalancer keyLoadBalancer = MicrosoftProperty.getTtsKeyLoadBalancer();
        return keyLoadBalancer.getKeyUsages();
    }

    @GetMapping("/session")
    public Map<String, ?> session(String tag) {
        if (StrUtil.isNotBlank(tag)) {
            return SessionCaches.getSessionMap(tag);
        }
        return SessionCaches.getAllSessions();
    }

    @GetMapping("/sessionCount")
    public String sessionCount() {
        Integer count = SessionCaches.getAllSessions().values()
                .stream().map(Map::size)
                .reduce(0, Integer::sum);
        return "当前ws在线数量：" +  count + "\n";
    }

    @GetMapping("/onlineCache")
    public Object onlineCache(String tag, boolean delete) {
        if (StrUtil.isNotBlank(tag)) {
            if (delete) {
                redisTemplate.opsForHash().delete(RedisPrefixKey.APP_WS_ONLINE, tag);
                return null;
            }
            return redisTemplate.opsForHash().get(RedisPrefixKey.APP_WS_ONLINE, tag);
        } else {
            if (delete) {
                redisTemplate.delete(RedisPrefixKey.APP_WS_ONLINE);
                return null;
            }
            return redisTemplate.opsForHash().entries(RedisPrefixKey.APP_WS_ONLINE);
        }
    }
}
