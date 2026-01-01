package com.yunjivip.cloud.api;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author: X-TAN
 * @date: 2021-05-05 14:15
 */
@EnableScheduling
@EnableAsync
@EnableDiscoveryClient
@SpringBootApplication(exclude ={DataSourceAutoConfiguration.class} )
@EnableDubbo
@ComponentScan({"com.yunjivip.cloud.api", "com.yunjivip.cloud.starter"})
public class ApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
    }
}
