package com.yunjivip.cloud.starter.provider.basic;

import cn.hutool.core.util.StrUtil;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;
import org.springframework.util.CollectionUtils;

import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * BinaryCache doing 二进制缓存
 * <p>
 * Created by mike on 2025/03/28
 */
public class BinaryCache {

    private static final int DEFAULT_QUEUE_CAPACITY = 5000;

    @SuppressWarnings("unchecked")
    private static final LoadingCache<String, BlockingQueue<byte[]>> binaryCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(5, TimeUnit.SECONDS)
            .removalListener(notification -> {
                BlockingQueue<byte[]> queue = (BlockingQueue<byte[]>) notification.getValue();
                if (queue != null) {
                    queue.clear();
                }
            }).build(new CacheLoader<String, BlockingQueue<byte[]>>() {
                @Override
                public BlockingQueue<byte[]> load(@NotNull String key) {
                    return new ArrayBlockingQueue<>(DEFAULT_QUEUE_CAPACITY);
                }
            });

    /**
     * 缓存二进制数据
     */
    @SneakyThrows
    public static void doing(String key, byte[] bytes) {
        doing(key, 0, bytes);
    }

    /**
     * 缓存二进制数据
     */
    @SneakyThrows
    public static void doing(String key, int queueCapacity, byte[] bytes) {
        if (StrUtil.isNotBlank(key) && bytes != null && bytes.length > 0) {
            try {
                if (queueCapacity > 0) {
                    binaryCache.get(key, () -> new ArrayBlockingQueue<>(queueCapacity)).put(bytes);
                } else {
                    binaryCache.get(key).put(bytes);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * 消费数据
     */
    public static void consume(String key, Consumer<byte[]> consumer) {
        consume(key, Duration.ofMillis(100), consumer);
    }

    /**
     * 消费数据
     */
    public static void consume(String key, Duration pollDuration, Consumer<byte[]> consumer) {
        if (StrUtil.isNotBlank(key) && consumer != null) {
            BlockingQueue<byte[]> queue = binaryCache.getIfPresent(key);
            if (queue != null) {
                try {
                    for (byte[] bytes; (bytes = queue.poll(pollDuration.toMillis(), TimeUnit.MILLISECONDS)) != null; ) {
                        consumer.accept(bytes);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    @SneakyThrows
    public static byte[] readAll(String key) {
        BlockingQueue<byte[]> queue = binaryCache.getIfPresent(key);
        if (!CollectionUtils.isEmpty(queue)) {
            try {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                for (byte[] bytes : queue) {
                    bos.write(bytes);
                }
                return bos.toByteArray();
            } finally {
                remove(key);
            }
        }
        return null;
    }

    /**
     * 移除缓存
     */
    public static void remove(String key) {
        if (StrUtil.isNotBlank(key)) {
            binaryCache.invalidate(key);
        }
    }
}
