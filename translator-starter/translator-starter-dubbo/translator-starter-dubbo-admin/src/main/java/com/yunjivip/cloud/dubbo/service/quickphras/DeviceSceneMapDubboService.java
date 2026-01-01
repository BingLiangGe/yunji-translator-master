package com.yunjivip.cloud.dubbo.service.quickphras;

import com.yunjivip.cloud.dubbo.dto.DeviceResourceDTO;

/**
 * 设备场景资源 Dubbo 服务接口
 * 用于提供设备资源（快捷语、视频、图片等）的远程调用能力
 */
public interface DeviceSceneMapDubboService {

   /**
    * 根据设备标签查询设备相关的资源数据
    * @param deviceTag 设备标签
    * @return 设备资源数据传输对象
    */
   DeviceResourceDTO queryResourceByDeviceTag(String deviceTag);
}
