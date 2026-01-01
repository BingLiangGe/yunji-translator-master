package com.yunjivip.cloud.starter.websocket.annotation;

import org.springframework.context.annotation.Import;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Import(com.yunjivip.cloud.starter.websocket.annotation.NettyWebSocketSelector.class)
public @interface EnableWebSocket {
}
