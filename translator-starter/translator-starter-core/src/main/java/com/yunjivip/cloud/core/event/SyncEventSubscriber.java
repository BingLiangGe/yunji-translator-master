package com.yunjivip.cloud.core.event;

/**
 * SyncEventSubscriber 同步事件订阅器
 * <p>
 * Created by mike on 2025/04/16
 *
 * @see EventSubscriber
 */
public interface SyncEventSubscriber<E extends Event> extends EventSubscriber<E> {
}
