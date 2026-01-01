package com.yunjivip.cloud.admin.dubbo.device;

import com.yunjivip.cloud.admin.service.DeviceShareService;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import com.yunjivip.cloud.dubbo.service.device.DeviceShareDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 设备共享 Dubbo服务
 * <p>
 * Created by mike on 2025/05/16
 */
@DubboService
public class DeviceShareDubboServiceImpl implements DeviceShareDubboService {

    @Autowired
    private DeviceShareService deviceShareService;

    @Override
    public String getOrCreateCode(Long appId, String deviceTag) {
        return deviceShareService.getOrCreateCode(appId, deviceTag);
    }

    @Override
    public void bind(String deviceTag, String code) {
        deviceShareService.bind(deviceTag, code);
    }

    @Override
    public void unbind(String deviceTag) {
        deviceShareService.unbind(deviceTag);
    }

    @Override
    public DeviceShareBindInfoDTO bindInfo(String deviceTag) {
        return deviceShareService.bindInfo(deviceTag);
    }

    @Override
    public void updateOnline(String deviceTag, boolean online) {
        deviceShareService.updateOnline(deviceTag, online);
    }
}
