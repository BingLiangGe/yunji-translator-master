package com.yunjivip.cloud.admin.cache;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.mapper.trans.TransRegionConfigMapper;
import com.yunjivip.cloud.admin.model.trans.channel.TransRegionConfig;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/9
 */
@Slf4j
@Component
public class TransRegionConfigCacheInit {


    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Autowired
    private TransRegionConfigMapper transRegionConfigMapper;


    /**
     * 是否强制更新
     * @param flag
     */
    public void init(boolean flag){
        List<TransRegionConfig> configs = transRegionConfigMapper.selectList(Wrappers.<TransRegionConfig>lambdaQuery()
                .isNotNull(TransRegionConfig::getRegionId)
                .isNotNull(TransRegionConfig::getDeviceTypeId));

        Map<String, List<TransRegionConfig>> stringListMap = convertMap(configs);

        Set<String> keySet = stringListMap.keySet();
        for (String key : keySet) {
            List<TransRegionConfig> transRegionConfigs = stringListMap.get(key);
            String[] split = key.split("&");
            String redisKey = RedisPrefixKey.channelsRegionMapKey(Integer.valueOf(split[0]), Integer.valueOf(split[1]));
            redisTemplate.delete(redisKey);
            redisTemplate.opsForList().leftPushAll(redisKey,transRegionConfigs);
        }

    }



    public Map<String,List<TransRegionConfig>> convertMap(List<TransRegionConfig> list){
        Map<String,List<TransRegionConfig>> map=new HashMap<>();
        list.forEach(config ->{
            List<TransRegionConfig> configList = map.get(String.format("%s&%s", config.getRegionId(), config.getDeviceTypeId()));
            if(configList==null){
                configList=new ArrayList<>();
            }
            configList.add(config);
            map.put(String.format("%s&%s",config.getRegionId(),config.getDeviceTypeId()),configList);
        });
        return map;
    }

}
