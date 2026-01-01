package com.yunjivip.cloud.dubbo.service;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.model.DeviceVo;
import com.yunjivip.cloud.dubbo.po.device.DeviceResourcePO;

import java.util.List;
import java.util.Map;

/**
 * 查询设备接口
 *
 * @author: X-TAN
 * @date: 2024-09-10
 */
public interface DeviceDubboService {

    /**
     * 设备是否存在
     *
     * @param deviceTag 设备号
     */
    Boolean existsByDeviceTag(String deviceTag);

    /**
     * 获取渠道ID
     *
     * @param deviceTag 设备号
     */
    Integer getRegionId(String deviceTag);

    /**
     * 获取设备信息
     */
    DeviceVo getByDeviceTag(String deviceTag);

    /**
     * 获取设备配置
     */
    JSONObject getDeviceConfig(String deviceTag);

    /**
     * 更新设备配置
     */
    void updateDeviceConfig(String deviceTag, JSONObject configJson);

    /**
     * 设置指定key设备配置
     */
    void setDeviceConfig(String deviceTag, String key, Object value);

    /**
     * 设置设备配置map
     */
    void setDeviceConfigMap(String deviceTag, Map<String, ?> configMap);

    /**
     * 获取指定key设备配置
     */
    Object getDeviceConfig(String deviceTag, String key);

    /**
     * 获取设备资源
     */
    List<DeviceResourcePO> getResources(String deviceTag, DeviceResourcePO query);
}
