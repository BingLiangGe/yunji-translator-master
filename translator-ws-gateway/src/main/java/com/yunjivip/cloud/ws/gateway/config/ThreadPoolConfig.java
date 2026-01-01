package com.yunjivip.cloud.ws.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;

/**
 * 线程池配置类
 *
 * @author: X-TAN
 * @date: 2021-06-01 18:42
 */
@Slf4j
@Configuration
public class ThreadPoolConfig implements AsyncUncaughtExceptionHandler {

    @Bean("saveRecordExecutor")
    public Executor editRecordExecutor() {
        ThreadPoolTaskExecutor threadPool = new ThreadPoolTaskExecutor();
        threadPool.setCorePoolSize(4); //核心数
        threadPool.setMaxPoolSize(8); // 最大线程数
        threadPool.setQueueCapacity(100); // 队列容量
        threadPool.setWaitForTasksToCompleteOnShutdown(true); // spring关机的时候可以等待该线程池的任务完成
        threadPool.setAwaitTerminationSeconds(4); // 只是用来做保存记录的线程池，最多X秒可以做完
        threadPool.setThreadNamePrefix("save-record-");
        threadPool.initialize();
        return threadPool;
    }

    @Override
    public void handleUncaughtException(Throwable throwable, Method method, Object... params) {
        log.info("异步处理Session异常 -> " + throwable.getMessage());
        log.info("方法名称 -> " + method.getName());
        for (Object param : params) {
            log.info("参数值 -> " + param);
        }
    }
}
