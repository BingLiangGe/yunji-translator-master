package com.yunjivip.cloud.admin.cache;

import com.yunjivip.cloud.admin.mapper.trans.TransChannelWeightMapper;
import com.yunjivip.cloud.admin.model.trans.channel.TransChannelWeight;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 翻译/语音服务提供者权重列表
 *
 * @author: X-TAN
 * @date: 2021-05-12 09:30
 */
@Slf4j
@Component
public class TransChannelWeightCacheInit {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TransChannelWeightMapper transChannelWeightMapper;

    public void init(boolean flag) {
        // 如果非强制更新，则查看缓存是否存在，如果全都已经存在了redis缓存，则不进行以下加载操作
        if (!flag && Stream.of(TranslationModeEnum.values()).allMatch(mode -> redisTemplate.hasKey(RedisPrefixKey.channelsWeightMapKey(mode)))) {
            return;
        }
        //获取所有的权重
        Map<TranslationModeEnum, Map<String, Integer>> weightDataSources = weightDataSources();

        //删除所有的权重
        Stream.of(TranslationModeEnum.values()).forEach(mode -> redisTemplate.delete(RedisPrefixKey.channelsWeightMapKey(mode)));

        //加载所有的权重
        //translator = t  weight = w
        weightDataSources.forEach((tk, tv) -> tv.forEach((wk, wv) -> redisTemplate.opsForZSet().add(RedisPrefixKey.channelsWeightMapKey(tk), wk, wv)));
        log.info(">>>>>>>>>>>>>>>>>>>>channels weight is Loaded.<<<<<<<<<<<<<<<<<<<<");
    }

    /**
     * 构建cache数据源
     *
     * @return
     */
    private Map<TranslationModeEnum, Map<String, Integer>> weightDataSources() {
        //枚举渠道服务类型字典-key对应数据库的code值
        Map<String, TranslationModeEnum> translationModeToMap = Stream.of(TranslationModeEnum.values()).collect(Collectors.toMap(TranslationModeEnum::name, translation -> translation));
        //通过服务类型分组权重
        //Map<String, List<TransChannelWeight>> weightMap = transChannelWeightMapper.selectList(null).stream().collect(Collectors.groupingBy(TransChannelWeight::getTransType));
        Map<String, List<TransChannelWeight>> weightMap = transChannelWeightMapper.selectEnableList().stream().collect(Collectors.groupingBy(TransChannelWeight::getTransType));

        //组成新数据结构
        Map<TranslationModeEnum, Map<String, Integer>> result = new HashMap<>(1 << 4);
        weightMap.forEach((k, v) -> {
            TranslationModeEnum mode = translationModeToMap.get(k);
            if (mode != null) {
                result.put(mode, transWeightConvertToModel(v));
            }
        });
        return result;
    }

    /**
     * 转换权重对象
     *
     * @param transWeights 数据库查询出的权重列表
     * @return
     */
    private Map<String, Integer> transWeightConvertToModel(List<TransChannelWeight> transWeights) {
        return transWeights.stream().collect(Collectors.toMap(TransChannelWeight::getChannelCode, TransChannelWeight::getWeight));
    }
}
