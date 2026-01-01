package com.yunjivip.cloud.api.config;

import com.yunjivip.cloud.api.property.BatchAsyncTranslationProperty;
import com.yunjivip.cloud.api.property.VoiceAsyncTransProperty;
import io.netty.util.concurrent.RejectedExecutionHandlers;
import jodd.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Method;
import java.util.concurrent.*;

/**
 * 线程池配置类
 *
 * @author: X-TAN
 * @date: 2021-06-01 18:42
 */
@Slf4j
@Configuration
public class ThreadPoolConfig implements AsyncUncaughtExceptionHandler {

    @Autowired
    private VoiceAsyncTransProperty property;

    @Autowired
    private BatchAsyncTranslationProperty batchAsyncTranslationProperty;

    @Bean("saveRecordExecutor")
    public Executor editRecordExecutor() {
        ThreadPoolTaskExecutor threadPool = new ThreadPoolTaskExecutor();
        threadPool.setCorePoolSize(10); //核心线程数
        threadPool.setMaxPoolSize(30); // 最大线程数
        threadPool.setQueueCapacity(100); // 队列容量
        threadPool.setWaitForTasksToCompleteOnShutdown(true); // spring关机的时候可以等待该线程池的任务完成
        threadPool.setAwaitTerminationSeconds(5); // 只是用来做保存记录的线程池，最多X秒可以做完
        threadPool.setThreadNamePrefix("save-record-");
        threadPool.initialize();
        return threadPool;
    }

    @Bean("taskExecutor")
    public Executor asyncExecutor() {
        ThreadPoolTaskExecutor threadPool = new ThreadPoolTaskExecutor();
        threadPool.setCorePoolSize(10); //核心线程数
        threadPool.setMaxPoolSize(30); // 最大线程数
        threadPool.setQueueCapacity(100); // 队列容量
        threadPool.setWaitForTasksToCompleteOnShutdown(true); // spring关机的时候可以等待该线程池的任务完成
        threadPool.setAwaitTerminationSeconds(5); // 只是用来做保存记录的线程池，最多X秒可以做完
        threadPool.setThreadNamePrefix("async-record-");
        threadPool.initialize();
        return threadPool;
    }

    @Bean("recordingToTextExecutor")
    public AsyncTaskExecutor recordingToTextExecutor(){
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(property.getCore()); //核心线程数
        executor.setMaxPoolSize(property.getMax()); // 最大线程数
        executor.setQueueCapacity(1000); // 队列容量
        executor.setWaitForTasksToCompleteOnShutdown(true); // spring关机的时候可以等待该线程池的任务完成
        executor.setAwaitTerminationSeconds(5); // 只是用来做保存记录的线程池，最多X秒可以做完
        executor.setThreadNamePrefix("recording-to-text-");
        executor.initialize();
        return executor;
    }

    @Bean("batchTranslationExecutor")
    public AsyncTaskExecutor batchTranslationExecutor(){
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(batchAsyncTranslationProperty.getCore()); //核心线程数
        executor.setMaxPoolSize(batchAsyncTranslationProperty.getMax()); // 最大线程数
        executor.setQueueCapacity(500); // 队列容量
        executor.setWaitForTasksToCompleteOnShutdown(true); // spring关机的时候可以等待该线程池的任务完成
        executor.setAwaitTerminationSeconds(5); // 只是用来做保存记录的线程池，最多X秒可以做完
        executor.setThreadNamePrefix("batch-translation-");
        executor.initialize();
        return executor;
    }


    @Override
    public void handleUncaughtException(Throwable throwable, Method method, Object... params) {
        log.info("异步处理Session异常 -> " + throwable.getMessage());
        log.info("方法名称 -> " + method.getName());
        for (Object param : params) log.info("参数值 -> " + param);
    }
}
