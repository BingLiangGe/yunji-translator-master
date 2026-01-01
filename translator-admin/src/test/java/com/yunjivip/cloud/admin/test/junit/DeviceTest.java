package com.yunjivip.cloud.admin.test.junit;

import com.yunjivip.cloud.admin.AdminApplication;
import com.yunjivip.cloud.admin.service.DeviceShareService;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = AdminApplication.class,
        properties = {
                "spring.main.allow-bean-definition-overriding=true",
                "spring.profiles.active=test"
        }
)
public class DeviceTest {

    @Autowired
    private DeviceDubboService deviceDubboService;
    @Autowired
    private DeviceShareService deviceShareService;

    @Test
    public void testHasDevice() {
        System.out.println(deviceDubboService.existsByDeviceTag("123"));
    }

    @Test
    public void testDeviceBind() {
        deviceShareService.bind("GZD6202409290072", "21CZ03");
    }

    @Test
    public void testDeviceBindInfo() {
        DeviceShareBindInfoDTO bindInfo = deviceShareService.bindInfo("MIKE123456");
        System.err.println("bindInfo = " + bindInfo);
    }
}
