package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.DeviceResourceDTO;
import com.yunjivip.cloud.dubbo.service.quickphras.DeviceSceneMapDubboService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.*;

/**
 * 设备场景资源接口
 * 提供根据设备标签查询资源的HTTP入口
 */
@RestController
@RequestMapping("/devicescenemap")
public class DeviceSceneMapController {

    @DubboReference
    private DeviceSceneMapDubboService deviceSceneMapDubboService;

    /**
     * 查询指定设备的资源信息
     * @param deviceTag 设备标签（通过请求参数传入）
     * @return 设备资源数据
     */
    @GetMapping("/resources")
    public Response<DeviceResourceDTO> getDeviceResources(@RequestParam("deviceTag") String deviceTag) {
        // 调用Dubbo服务获取设备资源数据，并封装为标准响应体返回
        DeviceResourceDTO data = deviceSceneMapDubboService.queryResourceByDeviceTag(deviceTag);
        return Response.ok(data);
    }
}
