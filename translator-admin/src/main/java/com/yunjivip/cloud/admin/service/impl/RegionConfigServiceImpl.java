package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.config.RegionConfigMapper;
import com.yunjivip.cloud.admin.service.RegionConfigService;
import com.yunjivip.cloud.admin.model.config.RegionConfig;
import org.springframework.stereotype.Service;

/**
 * 渠道配置 ServiceImpl
 * <p>
 * Created by mike on 2025/04/23
 *
 * @see ServiceImpl
 * @see RegionConfigService
 */
@Service
@DS("yunguanjia")
public class RegionConfigServiceImpl extends ServiceImpl<RegionConfigMapper, RegionConfig> implements RegionConfigService {

}
