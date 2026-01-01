package com.yunjivip.cloud.api.controller;

import cn.hutool.core.util.StrUtil;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.po.device.DeviceResourcePO;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 设备资源 Controller
 * <p>
 * Created by mike on 2025/06/06
 */
@RestController
@RequestMapping("/device/resource")
public class DeviceResourceController {

    @DubboReference
    private DeviceDubboService deviceDubboService;

    /**
     * 获取设备静态资源
     */
    @GetMapping("/list")
    public Response<List<DeviceResourcePO>> list(@ApiAuth ApiAuthEntity apiAuth, DeviceResourcePO query,
                                                 @RequestHeader(value = "lang", required = false) String lang,
                                                 @RequestHeader(value = "package", required = false) String appPackage) {
        query.setRegionId(apiAuth.getRegionId());
        query.setLang(StrUtil.blankToDefault(lang, query.getLang()));
        query.setAppPackage(StrUtil.blankToDefault(appPackage, query.getAppPackage()));
        return Response.ok(deviceDubboService.getResources(apiAuth.getTag(), query));
    }
}
