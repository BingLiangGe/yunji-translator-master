package com.yunjivip.cloud.admin.cache;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.mapper.trans.TransChannelMapper;
import com.yunjivip.cloud.admin.model.trans.channel.TransChannel;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.dubbo.vo.trans.TransChannelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 语音/翻译服务提供方信息缓存
 *
 * @author: X-TAN
 * @date: 2021-05-11 17:50
 */
@Slf4j
@Component
public class TransChannelCacheInit {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TransChannelMapper transChannelMapper;

    protected void init(boolean flag) {
        this.channelsDataSourcesInit(flag);
    }

    /**
     * @Author face
     * @Description 加载通道信息
     * @Date 2021/11/10
     **/
    private void channelsDataSourcesInit(boolean flag) {
        //如果不需要强制刷新，如果redis存在的情况下，判断redis是否存在缓存，如果存在不再加载
        if (!flag) {
            Boolean hasKey = redisTemplate.hasKey(RedisPrefixKey.CHANNELS_INFO);
            if (null != hasKey && hasKey) {
                return;
            }
        }
        //redis不存在，则查询mysql将数据加载进入redis中，并记录进入缓存中
        List<TransChannelVO> transChannelsModels = transChannelMapper.selectList(Wrappers.<TransChannel>lambdaQuery().eq(TransChannel::getStatus,1))
                .stream()
                .map(item -> {
                    TransChannelVO transChannelVO = new TransChannelVO();
                    BeanUtils.copyProperties(item, transChannelVO);
                    return transChannelVO;
                })
                .collect(Collectors.toList());
        Map<String, TransChannelVO> transChannelMap = transChannelsModels.stream().collect(Collectors.toMap(TransChannelVO::getChannelCode, mapper -> mapper));
        log.info("加载通道信息:{}",transChannelMap.size());
        redisTemplate.delete(RedisPrefixKey.CHANNELS_INFO);
        redisTemplate.opsForHash().putAll(RedisPrefixKey.CHANNELS_INFO, transChannelMap);
    }
}
