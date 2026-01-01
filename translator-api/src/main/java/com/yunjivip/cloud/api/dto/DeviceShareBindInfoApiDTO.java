package com.yunjivip.cloud.api.dto;

import cn.hutool.core.collection.CollUtil;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 设备共享绑定信息
 * <p>
 * Created by mike on 2025/05/17
 */
@Data
public class DeviceShareBindInfoApiDTO {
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
    private List<String> bindDeviceTags;

    public DeviceShareBindInfoApiDTO(DeviceShareBindInfoDTO bindInfoDTO) {
        if (bindInfoDTO != null) {
            this.deviceTag = bindInfoDTO.getDeviceTag();
            this.masterDeviceTag = bindInfoDTO.getMasterDeviceTag();
            List<DeviceShareBindInfoDTO> bindDevices = bindInfoDTO.getBindDevices();
            if (CollUtil.isNotEmpty(bindDevices)) {
                this.bindDeviceTags = bindDevices.stream()
                        .map(DeviceShareBindInfoDTO::getDeviceTag).collect(Collectors.toList());
            }
        }
    }
}
