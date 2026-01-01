package com.yunjivip.cloud.ws.gateway.lang.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.InnerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 翻译/语言服务三方提供者权重列表缓存操作
 *
 * @author: X-TAN
 * @date: 2021-05-12 10:01
 */
@Component
public class TransChannelWeightCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    /**
     * 使用loadingCache构建本地缓存，利用过期时间，异步刷新本地缓存
     */
//    private final LoadingCache<TranslationModeEnum, List<TranslatorNameEnum>> translatorZSetByModeCache = CacheBuilder.newBuilder()
//            .maximumSize(Integer.MAX_VALUE)
//            .build(new CacheLoader<TranslationModeEnum, List<TranslatorNameEnum>>() {
//                @Override
//                public List<TranslatorNameEnum> load(TranslationModeEnum key) {
//                    return getChannelWeightListByRedis(key);
//                }
//            });

    /**
     * 从redis返回渠道权重排行榜
     *
     * @param mode 翻译类型
     * @return
     */
    private List<TranslatorNameEnum> getChannelWeightListByRedis(TranslationModeEnum mode) {
        Set<Object> range = redisTemplate.opsForZSet().range(RedisPrefixKey.channelsWeightMapKey(mode), 0, -1);
        return Optional.ofNullable(range)
                .orElseThrow(() -> new InnerException("渠道权重排行榜不存在，请检查" + mode + "服务的渠道权重排行榜"))
                 .stream()
                .map(item -> TranslatorNameEnum.getTranslatorName(item.toString()))
                .collect(Collectors.toList());
    }

    /**
     * 从缓存中获取权重列表
     *
     * @param mode
     * @return
     */
    public List<TranslatorNameEnum> getChannelWeightList(TranslationModeEnum mode) {
        //return translatorZSetByModeCache.getUnchecked(mode);
      return this.getChannelWeightListByRedis(mode);
    }

}
