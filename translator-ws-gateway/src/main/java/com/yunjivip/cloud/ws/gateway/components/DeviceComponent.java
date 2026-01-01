package com.yunjivip.cloud.ws.gateway.components;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.model.DeviceVo;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

@Component
public class DeviceComponent {

    @DubboReference
    private DeviceDubboService deviceDubboService;

    public Boolean existsByDeviceTag(String deviceTag) {
        return deviceDubboService.existsByDeviceTag(deviceTag);
    }

    public Integer getRegionId(String deviceTag) {
        return deviceDubboService.getRegionId(deviceTag);
    }

    public DeviceVo getByDeviceTag(String deviceTag) {
        return deviceDubboService.getByDeviceTag(deviceTag);
    }

    public JSONObject getDeviceConfig(String deviceTag) {
        return deviceDubboService.getDeviceConfig(deviceTag);
    }
}
