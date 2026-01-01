package com.yunjivip.cloud.core.event;

import java.util.function.Consumer;

/**
 * EventSubscriber 事件订阅器，默认异步处理
 * <p>
 * Created by mike on 2025/04/15
 */
public interface EventSubscriber<E extends Event> extends Consumer<E> {
    /**
     * 处理事件
     */
    @Override
    void accept(E event);
}
