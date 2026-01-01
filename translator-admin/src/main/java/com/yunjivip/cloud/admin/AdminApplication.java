package com.yunjivip.cloud.admin;

import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 管理系统
 *
 * @author: X-TAN
 * @date: 2021-05-05 13:19
 */

@EnableAsync
@EnableScheduling
@EnableAspectJAutoProxy
@EnableDiscoveryClient
@SpringBootApplication
@EnableDubbo(scanBasePackages = "com.yunjivip.cloud.admin.dubbo")
@ComponentScan({
        "com.yunjivip.cloud"
})
@Slf4j
@MapperScan(value = "com.yunjivip.cloud.admin.mapper")
public class AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
        log.info("启动服务成功:admin");
    }
}
