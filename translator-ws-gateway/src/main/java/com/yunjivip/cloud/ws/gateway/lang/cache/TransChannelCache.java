package com.yunjivip.cloud.ws.gateway.lang.cache;

import com.alibaba.fastjson.JSON;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableMap;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransChannelVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 语音/翻译服务提供方信息缓存操作
 *
 * @author: X-TAN
 * @date: 2021-05-11 17:50
 */
@Slf4j
@Component
public class TransChannelCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 使用loadingCache构建本地缓存，利用过期时间，异步刷新本地缓存
     */
    private final LoadingCache<TranslatorNameEnum, TransChannelVO> channelsEntityByCodeMap = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .build(new CacheLoader<TranslatorNameEnum, TransChannelVO>() {
                @Override
                public TransChannelVO load(TranslatorNameEnum key) {
                    return (TransChannelVO) redisTemplate.opsForHash().get(RedisPrefixKey.CHANNELS_INFO, key.name());
                }
            });

    /**
     * 从内存中获取对象，如果没有则从redis中获取
     *
     * @param translator 通道枚举值
     * @return
     */
    public TransChannelVO getTransChannel(TranslatorNameEnum translator) {
        return channelsEntityByCodeMap.getUnchecked(translator);
    }

    /**
     * 清空缓存
     */
    public void refreshCache(){
        synchronized (channelsEntityByCodeMap) {
            channelsEntityByCodeMap.invalidateAll();
        }
    }


    /**
     * 获取传入翻译通道支持的文件格式列表
     *
     * @param translatorName 通道枚举值
     * @param mode           业务类型
     * @return
     */
    public Set<String> getFormats(TranslatorNameEnum translatorName, TranslationModeEnum mode) {
        TransChannelVO transChannel = getTransChannel(translatorName);
        String listStr;
        switch (mode) {
            case ASR:
                listStr = transChannel.getAsrAudioFormats();
                break;
            case TTS:
                listStr = transChannel.getTtsUrlAudioFormats();
                break;
            default:
                return new HashSet<>();
        }
        if (StringUtils.isBlank(listStr)) {
            return new HashSet<>();
        }
        return JSON.parseArray(listStr)
                .stream()
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

}
