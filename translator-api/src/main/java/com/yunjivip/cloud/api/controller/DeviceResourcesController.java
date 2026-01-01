package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.api.vo.DeviceResourceInfoVO;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.dubbo.dto.DeviceResourceInfoDto;
import com.yunjivip.cloud.dubbo.service.device.DeviceResourcesDubboService;
import com.yunjivip.cloud.dubbo.service.quickphras.DeviceMediaDubboService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.yunjivip.cloud.core.model.Response;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/device/resources")
public class DeviceResourcesController {

    @DubboReference
    private DeviceResourcesDubboService deviceResourcesDubboService;


    @DubboReference
    private DeviceMediaDubboService deviceMediaDubboService;


    /**
     * 查询设备的图片/视频资源列表
     *
     * @param auth 认证信息（用于获取设备 tag）
     * @param type 1=图片，2=视频
     * @return 响应封装
     */
    @GetMapping("/list")
    public Response<List<DeviceResourceInfoDto>> getDeviceResourceList(
            @ApiAuth ApiAuthEntity auth,
            @RequestParam(name = "type") Integer type) {
        String tag = auth.getTag();
        Integer regionId = auth.getRegionId();
        // 1. 统一声明并初始化变量
        List<DeviceResourceInfoDto> list = Collections.emptyList();


        // 2. 分流处理
        if (type == 1) {
            list = deviceMediaDubboService.getBannerListByDeviceTag(tag,regionId);
        } else if (type == 2) {
            list = deviceMediaDubboService.getVideoListByDeviceTag(tag,regionId);
        }
        return Response.ok(list);

    }
}
