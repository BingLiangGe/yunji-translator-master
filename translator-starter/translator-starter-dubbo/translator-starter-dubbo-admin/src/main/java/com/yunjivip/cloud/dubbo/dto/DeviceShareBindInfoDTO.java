package com.yunjivip.cloud.dubbo.dto;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备共享绑定信息 DTO
 * <p>
 * Created by mike on 2025/05/16
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeviceShareBindInfoDTO implements Serializable {
    /**
     * 当前设备
     */
    private String deviceTag;
    /**
     * 绑定主设备
     */
    private String masterDeviceTag;
    /**
     * 绑定从设备集合
     */
    private List<DeviceShareBindInfoDTO> bindDevices;

    /**
     * 移除绑定信息
     */
    public void removeBindDevice(String deviceTag) {
        if (CollUtil.isNotEmpty(bindDevices)) {
            bindDevices.removeIf(bindInfo -> StrUtil.equals(bindInfo.getDeviceTag(), deviceTag));
        }
    }

    /**
     * 是否有绑定的设备
     */
    @JsonIgnore
    @JSONField(serialize = false)
    public boolean hasBindDevices() {
        return masterDeviceTag != null || CollUtil.isNotEmpty(bindDevices);
    }

    /**
     * 获取需要推送消息的设备
     */
    @JsonIgnore
    @JSONField(serialize = false)
    public List<String> getPushDeviceTags() {
        List<String> pushDeviceTags = new ArrayList<>();
        if (masterDeviceTag != null) {
            pushDeviceTags.add(masterDeviceTag);
        }
        if (CollUtil.isNotEmpty(bindDevices)) {
            bindDevices.stream()
                    .map(DeviceShareBindInfoDTO::getDeviceTag)
                    .forEach(pushDeviceTags::add);
        }
        return pushDeviceTags;
    }

    /**
     * 获取合并的设备绑定关系集合
     */
    @JsonIgnore
    @JSONField(serialize = false)
    public Map<String, DeviceShareBindInfoDTO> getMergedBindDevices() {
        Map<String, DeviceShareBindInfoDTO> bindMap = new HashMap<>();
        bindMap.put(getDeviceTag(), this);
        if (masterDeviceTag != null) {
            DeviceShareBindInfoDTO masterDevice = new DeviceShareBindInfoDTO();
            masterDevice.setDeviceTag(masterDeviceTag);
            masterDevice.setBindDevices(ListUtil.toList(
                    new DeviceShareBindInfoDTO(getDeviceTag(), masterDeviceTag, null)));
            bindMap.put(masterDeviceTag, masterDevice);
        }
        if (CollUtil.isNotEmpty(bindDevices)) {
            for (DeviceShareBindInfoDTO bindDevice : bindDevices) {
                bindMap.put(bindDevice.getDeviceTag(), bindDevice);
            }
        }
        return bindMap;
    }

    @JsonIgnore
    @JSONField(serialize = false)
    public String getFirstBindDeviceTag() {
        if (CollUtil.isNotEmpty(bindDevices)) {
            return bindDevices.get(0).getDeviceTag();
        }
        return null;
    }
}
