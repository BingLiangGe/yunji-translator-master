package com.yunjivip.cloud.starter.websocket.pool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;

import java.lang.reflect.Method;

@Slf4j
public class ThreedPoolExceptionHandler implements AsyncUncaughtExceptionHandler {
    @Override
    public void handleUncaughtException(Throwable throwable, Method method, Object... obj) {
        log.info("异步处理Session异常 -> " + throwable.getMessage());
        log.info("方法名称 -> " + method.getName());
        for (Object param : obj) {
            log.info("参数值 -> " + param);
        }
    }

}

