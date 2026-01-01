package com.yunjivip.cloud.dubbo.service.config;

import com.alibaba.fastjson.JSONObject;

/**
 * 渠道配置Dubbo服务
 * <p>
 * Created by mike on 2025/04/23
 */
public interface RegionConfigDubboService {

    /**
     * 获取渠道配置
     */
    JSONObject getConfig(Integer regionId);
}
