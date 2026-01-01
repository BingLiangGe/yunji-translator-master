package com.yunjivip.cloud.ws.gateway.test.junit;

import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import com.yunjivip.cloud.ws.gateway.WsGatewayApplication;
import org.apache.dubbo.config.annotation.DubboReference;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = WsGatewayApplication.class,
        properties = {
                "spring.main.allow-bean-definition-overriding=true",
                "spring.profiles.active=test"
        }
)
public class DeviceTest {

        @DubboReference
        private DeviceDubboService deviceDubboService;

        @Test
        public void test(){
                System.out.println(deviceDubboService.existsByDeviceTag("021234092195"));
        }

}
