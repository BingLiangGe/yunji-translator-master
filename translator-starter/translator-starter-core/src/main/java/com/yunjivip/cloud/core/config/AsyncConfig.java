package com.yunjivip.cloud.core.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * AsyncConfig @Async注解默认异步线程池配置
 * <p>
 * Created by mike on 2025/03/02
 *
 * @see AsyncConfigurer
 */
@Slf4j
public class AsyncConfig implements AsyncConfigurer {

    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(Runtime.getRuntime().availableProcessors() * 2);
        executor.setMaxPoolSize(500);
        executor.setQueueCapacity(5000);
        executor.setKeepAliveSeconds(60); // 设置非核心线程的空闲存活时间为60秒
        executor.setAllowCoreThreadTimeOut(true);
        executor.setThreadGroupName("async-group");
        executor.setThreadNamePrefix("async-");
        executor.setThreadPriority(Thread.MIN_PRIORITY);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) -> {
            String paramsMessage = IntStream.range(0, params.length).mapToObj(i -> {
                Object param = params[i];
                return "参数值 -> [" + i + "] = " + param;
            }).collect(Collectors.joining("\n"));
            log.error("异步方法处理异常 -> {}#{}\n{}", method.getDeclaringClass().getName(), method.getName(),
                    paramsMessage, ex);
        };
    }
}
