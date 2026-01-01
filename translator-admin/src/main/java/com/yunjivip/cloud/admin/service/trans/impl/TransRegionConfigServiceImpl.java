package com.yunjivip.cloud.admin.service.trans.impl;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.trans.TransRegionConfigMapper;
import com.yunjivip.cloud.admin.model.trans.channel.TransRegionConfig;
import com.yunjivip.cloud.admin.service.trans.TransRegionConfigService;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/9
 */
@Service
public class TransRegionConfigServiceImpl extends ServiceImpl<TransRegionConfigMapper, TransRegionConfig> implements TransRegionConfigService {

    @Override
    public List<TransRegionConfig> selectTransRegionConfigByTag(String tag) {
        if (StringUtils.isEmpty(tag)) {
            return null;
        }
        List<TransRegionConfig> configs = this.list(Wrappers.<TransRegionConfig>lambdaQuery()
                .eq(TransRegionConfig::getTag, tag)
        );
        return configs;
    }

    @Override
    public List<TransRegionConfig> selectTransRegionConfig(Integer regionId, Integer deviceTypeId) {
        if (regionId <= 0) {
            return null;
        }
        if (deviceTypeId == null) {
            deviceTypeId = 0;
        }
        List<TransRegionConfig> configs = this.list(Wrappers.<TransRegionConfig>lambdaQuery()
                .eq(TransRegionConfig::getRegionId, regionId)
                .eq(TransRegionConfig::getDeviceTypeId, deviceTypeId)
        );
        return configs;
    }

    @Override
    public TransRegionConfig selectConfigByLang(Integer from, Integer to, String mode) {
        return baseMapper.selectOne(Wrappers.<TransRegionConfig>lambdaQuery()
                .eq(TransRegionConfig::getFromId, from)
                .eq(TransRegionConfig::getToId, to)
                .eq(TransRegionConfig::getTransType, mode)
                .eq(TransRegionConfig::isEnable, true));
    }
}
