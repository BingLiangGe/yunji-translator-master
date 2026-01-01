package com.yunjivip.cloud.dubbo.service.device;

import com.yunjivip.cloud.dubbo.dto.DeviceResourceInfoDto;

import java.util.List;

/**
 * 文件资源接口
 */
public interface DeviceResourcesDubboService {

    List<DeviceResourceInfoDto> getDeviceResourceList(String deviceTag,Integer type);
}
