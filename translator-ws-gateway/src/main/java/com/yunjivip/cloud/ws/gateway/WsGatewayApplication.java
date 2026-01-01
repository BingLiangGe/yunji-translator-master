package com.yunjivip.cloud.ws.gateway;


import cn.hutool.extra.spring.EnableSpringUtil;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCache;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCaches;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;

@Slf4j
@EnableDubbo
@EnableAsync(proxyTargetClass = true)
@EnableScheduling
@EnableSpringUtil
@EnableAspectJAutoProxy
@EnableDiscoveryClient
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class
}, scanBasePackages = {"com.yunjivip.cloud"})
public class WsGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(WsGatewayApplication.class, args);
        log.info("启动服务成功:wsGateway");
    }

    @Component
    final static class CustomSpringApplication implements ApplicationContextAware {
        private static ApplicationContext applicationContext;

        @Override
        public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
            if (CustomSpringApplication.applicationContext == null) {
                CustomSpringApplication.applicationContext = applicationContext;
            }
        }
    }

    @Slf4j
    @Component
    final static class ShutdownApplicationListener implements ApplicationRunner {
        @Autowired
        private SessionCache sessionCache;

        @Override
        public void run(ApplicationArguments args) {
            Runtime.getRuntime().addShutdownHook(new ShutdownTask(sessionCache));
        }
    }

    @Slf4j
    final static class ShutdownTask extends Thread {
        private SessionCache sessionCache;

        public ShutdownTask(SessionCache sessionCache) {
            this.sessionCache = sessionCache;
        }

        @Override
        public void run() {
            log.info("关闭应用程序前回收系统资源. 翻译WS连接");
            Map<String, Session> allSession = sessionCache.getAllSession();
            Collection<Session> values = allSession.values();
            for (Session value : values) {
                value.close();
            }
            SessionCaches.closeAllSession();
        }
    }
}
