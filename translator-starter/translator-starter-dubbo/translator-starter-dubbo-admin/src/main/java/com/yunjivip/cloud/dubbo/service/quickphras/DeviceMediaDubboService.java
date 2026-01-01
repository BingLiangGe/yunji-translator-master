package com.yunjivip.cloud.dubbo.service.quickphras;

import com.yunjivip.cloud.dubbo.dto.DeviceResourceInfoDto;

import java.util.List;

public interface DeviceMediaDubboService {
    /**
     * 查询设备轮播图资源
     * @param deviceTag 设备标签
     * @return 轮播图列表
     */
    List<DeviceResourceInfoDto> getBannerListByDeviceTag(String deviceTag,Integer regionId);

    /**
     * 查询设备视频资源
     * @param deviceTag 设备标签
     * @return 视频列表
     */
    List<DeviceResourceInfoDto> getVideoListByDeviceTag(String deviceTag,Integer regionId);
}
