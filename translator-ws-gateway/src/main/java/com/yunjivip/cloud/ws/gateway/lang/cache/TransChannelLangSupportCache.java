package com.yunjivip.cloud.ws.gateway.lang.cache;

import cn.hutool.core.collection.CollUtil;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 通道语言支持缓存操作
 *
 * @author: X-TAN
 * @date: 2021-05-11 20:57
 */
@Component
public class TransChannelLangSupportCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final Map<String, Boolean> loadAllStateCache = new ConcurrentHashMap<>();

    /**
     * 组合cacheKey
     *
     * @param mode       业务模式
     * @param translator 三方服务码
     * @return
     */
    private String getMapKey(TranslationModeEnum mode, TranslatorNameEnum translator) {
        return String.format("%s-%s", mode, translator);
    }

    /**
     * 本地语言支持数据源缓存池
     */
    private final LoadingCache<String, LoadingCache<Integer, Optional<TransLangSupportVO>>> langCache = CacheBuilder.newBuilder()
            .maximumSize(1 << 5)
            .build(new CacheLoader<String, LoadingCache<Integer, Optional<TransLangSupportVO>>>() {
                @Override
                public LoadingCache<Integer, Optional<TransLangSupportVO>> load(String key) {
                    String[] split = key.split("-");
                    return createCache(TranslationModeEnum.getEnum(split[0]), TranslatorNameEnum.getTranslatorName(split[1]));
                }
            });

    /**
     * 动态创建通达与语言支持的Cache
     * 使用loadingCache构建本地缓存，利用过期时间，异步刷新本地语言支持缓存
     */
    private LoadingCache<Integer, Optional<TransLangSupportVO>> createCache(TranslationModeEnum mode, TranslatorNameEnum translator) {
        return CacheBuilder.newBuilder()
                .maximumSize(Integer.MAX_VALUE)
                .build(new CacheLoader<Integer, Optional<TransLangSupportVO>>() {
                    @Override
                    public Optional<TransLangSupportVO> load(Integer key) {
                        Object o = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(mode, translator), key.toString());
                        return null != o ? Optional.of((TransLangSupportVO) o) : Optional.empty();
                    }
                });
    }

    /**
     * 清空缓存
     */
    public void refreshCache(){
        synchronized (langCache){
            langCache.invalidateAll();
        }
    }

    /**
     * 获取三方语言支持
     *
     * @param translator 三方服务码
     * @param mode       业务模式(ASR,TT,TTS)
     * @param langId     语言id
     * @return
     */
    public TransLangSupportVO getTransLangSupportVo(TranslatorNameEnum translator, TranslationModeEnum mode, Integer langId) {
        if (langId == null) {
            return null;
        }
        Optional<TransLangSupportVO> unchecked = langCache.getUnchecked(getMapKey(mode, translator)).getUnchecked(langId);
        return unchecked.orElse(null);
    }

    /**
     * @param translator 三方服务码
     * @param mode       业务模式
     * @param langId     语言id
     * @return
     */
    public boolean exist(TranslatorNameEnum translator, TranslationModeEnum mode, Integer langId) {
        return langCache.getUnchecked(getMapKey(mode, translator)).getUnchecked(langId).isPresent();
    }

    /**
     * 一次性加载所有渠道对应的翻译模型
     *
     * @param translator 三方服务码
     * @param mode 业务模式
     */
    public List<TransLangSupportVO> loadAllLangSupports(TranslatorNameEnum translator, TranslationModeEnum mode) {
        String mapKey = getMapKey(mode, translator);
        Boolean loadState = loadAllStateCache.computeIfAbsent(mapKey, k -> {
            List<Object> supports = redisTemplate.opsForHash().values(RedisPrefixKey.channelsLanguageMapKey(mode, translator));
            if (CollUtil.isNotEmpty(supports)) {
                List<TransLangSupportVO> list = supports.stream().map(o -> (TransLangSupportVO) o).collect(Collectors.toList());
                Map<Integer, Optional<TransLangSupportVO>> langMap = list.stream().collect(Collectors.toMap(TransLangSupportVO::getLangId, Optional::of));
                LoadingCache<Integer, Optional<TransLangSupportVO>> cache = createCache(mode, translator);
                cache.putAll(langMap);
                langCache.put(getMapKey(mode, translator), cache);
            }
            return true;
        });
        if (loadState) {
            LoadingCache<Integer, Optional<TransLangSupportVO>> cache = langCache.getIfPresent(mapKey);
            if (cache != null) {
                return cache.asMap().values().stream().filter(Optional::isPresent)
                        .map(Optional::get).collect(Collectors.toList());
            }
        }
        return Collections.emptyList();
    }
}
