package com.yunjivip.cloud.gateway;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 如果有需要动态刷新的参数请在nacos配置中心新建动态参数配置文件，trans-gateway-dynamic
 * 并在当前启动类加上@NacosConfigurationProperties(dataId = "trans-gateway-dynamic", autoRefreshed = true)
 */
@EnableAsync
@EnableDubbo
@RestController
@EnableAspectJAutoProxy
@SpringCloudApplication
@ComponentScan({"com.yunjivip.cloud.gateway", "com.yunjivip.cloud.starter.redis"})
@Slf4j
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
        log.info("启动服务成功:gateway");
    }

    @RequestMapping("fallback")
    public Response<Void> fallback() {
        log.warn("请求被熔断了");
        return Response.fail(ResponseStatus.SERVICE_UNAVAILABLE);
    }
}
