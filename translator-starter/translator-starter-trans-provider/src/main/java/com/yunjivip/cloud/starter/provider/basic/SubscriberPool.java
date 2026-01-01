package com.yunjivip.cloud.starter.provider.basic;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberInitDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 订阅者池化，先不做初始化，后面维护再做初始化
 *
 * @author: X-TAN
 * @date: 2024-09-04
 */
@Slf4j
public abstract class SubscriberPool<T extends Subscriber> {

    /**
     * 网优使用中连接的容器
     */
    protected final LoadingCache<String, T> usePool = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(15, TimeUnit.SECONDS)
            .removalListener(this::removalListener)
            .build(new CacheLoader<String, T>() {
                @Override
                public T load(@Nullable String key) {
                    return null;
                }
            });

    /**
     * 获取第三方订阅者
     *
     * @param init 如果获取不到则初始化一份
     * @param sid  唯一标识
     * @return
     */
    public T getSubscriber(String sid, SubscriberInitDto init) {
        // 提供一个回调方法来销毁回收连接
        T subscriber = usePool.getIfPresent(sid);
        if (Objects.nonNull(subscriber)) {
            return subscriber;
        }
        synchronized (sid) {
            subscriber = usePool.getIfPresent(sid);
            if (Objects.nonNull(subscriber)) {
                return subscriber;
            }
            init.setEndCallback(usePool::invalidate);
            subscriber = init(init);
            usePool.put(sid, subscriber);
        }
        return subscriber;
    }

    public T getSubscriber(String sid) {
        return usePool.getIfPresent(sid);
    }


    /**
     * @param init 第三方初始化配置
     * @return
     */
    protected abstract T init(SubscriberInitDto init);

    /**
     * 连接从使用中移除，并回归到连接池中
     */
    protected void removalListener(RemovalNotification<String, T> notification) {
        T subscriber = notification.getValue();
        System.out.println("连接使用完成 -> " + subscriber.getSid());
        log.info("连接使用完成 -> {}", subscriber.getSid());
        subscriber.release();
        subscriber.close();
    }

}
