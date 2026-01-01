package com.yunjivip.cloud.admin.dubbo.config;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.admin.model.config.RegionConfig;
import com.yunjivip.cloud.admin.service.RegionConfigService;
import com.yunjivip.cloud.dubbo.service.config.RegionConfigDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * 渠道配置Dubbo服务实现类
 * <p>
 * Created by mike on 2025/04/23
 *
 * @see RegionConfigDubboService
 */
@DubboService
public class RegionConfigDubboServiceImpl implements RegionConfigDubboService {

    @Autowired
    private RegionConfigService regionConfigService;

    @Override
    public JSONObject getConfig(Integer regionId) {
        RegionConfig regionConfig = regionConfigService.getById(regionId);
        return Optional.ofNullable(regionConfig).map(RegionConfig::toJson).orElseGet(JSONObject::new);
    }
}
