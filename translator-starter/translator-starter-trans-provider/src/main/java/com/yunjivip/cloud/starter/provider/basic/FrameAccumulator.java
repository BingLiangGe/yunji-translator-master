package com.yunjivip.cloud.starter.provider.basic;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.thread.ExecutorBuilder;
import cn.hutool.core.thread.NamedThreadFactory;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.RandomUtil;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalCause;
import com.google.common.cache.RemovalListener;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;

import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * FrameAccumulatorManager 攒帧器
 * <p>
 * Created by mike on 2025/03/16
 */
@Slf4j
@Component
public class FrameAccumulator implements DisposableBean {

    @Getter
    @Setter(AccessLevel.PRIVATE)
    @Accessors(chain = true)
    @Builder(builderMethodName = "create")
    public static class Config {
        @Builder.Default
        private int channels = 1;                // 声道数
        @Builder.Default
        private int bitsPerSample = 16;          // 位深（每个样本bits数）
        @Builder.Default
        private int samplesPerSecond = 16000;    // 采样率 Hz（每秒发送样本数）
        @Builder.Default
        private int frameSize = 1280;           // 每次间隔发送帧字节数
        @Builder.Default
        private boolean allowPartialFlush = true; // 是否允许发送不完整帧

        private void validate() {
            Assert.isTrue(channels == 1 || channels == 2, "channels must is 1 or 2");
            Assert.isTrue(bitsPerSample == 16, "bitsPerSample must is 16");
            Assert.isTrue(samplesPerSecond == 16000, "samplesPerSecond must is 16000");
            Assert.isTrue(frameSize > 0 && frameSize < 1024 * 10, "frameSize out of range");
        }
    }

    private static final int MAX_PENDING_FRAMES = 1000; // 待发送队列最大容量
    private static final int MAX_BUFFER_CAPACITY = 16 * 1024; // 缓冲区最大容量（16KB）

    private final ThreadPoolExecutor workerPool = ExecutorBuilder.create()
            .setCorePoolSize(Runtime.getRuntime().availableProcessors() * 2)
            .setMaxPoolSize(100)
            .setKeepAliveTime(3, TimeUnit.MINUTES)
            .setWorkQueue(new LinkedBlockingQueue<>(1000))
            .setThreadFactory(new NamedThreadFactory("frame-", true))
            .setHandler(new ThreadPoolExecutor.AbortPolicy())
            .build();
    private final Cache<String, Accumulator> accumulatorCache = CacheBuilder.newBuilder()
            .expireAfterAccess(5, TimeUnit.MINUTES)
            .removalListener((RemovalListener<String, Accumulator>) notification -> {
                RemovalCause cause = notification.getCause();
                Accumulator accumulator = notification.getValue();
                if (accumulator != null) {
                    if (cause == RemovalCause.EXPIRED) {
                        accumulator.config.setAllowPartialFlush(false); // 禁止部分帧发送
                    }
                    try {
                        accumulator.forceFlush();
                        accumulator.cleanup();
                    } catch (Exception e) {
                        log.error("==> 残留帧数据发送失败: groupId={}", notification.getKey(), e);
                    }
                }
            }).build();

    @Override
    public void destroy() {
        workerPool.shutdownNow();
        accumulatorCache.invalidateAll();
    }

    /**
     * 添加攒帧配置
     *
     * @param groupId       组id
     * @param customConfig  自定义配置
     * @param frameConsumer 数据帧消费者
     */
    public void addConfig(String groupId, Config customConfig, Consumer<byte[]> frameConsumer) {
        Assert.notNull(customConfig, "customConfig must not be null");
        Assert.notNull(frameConsumer, "frameConsumer must not be null");
        customConfig.validate();
        accumulatorCache.put(groupId, new Accumulator(customConfig, frameConsumer));
    }

    /**
     * 添加帧数据到指定组队列
     *
     * @param groupId 组id
     * @param data    字节数据
     */
    public void addFrame(String groupId, byte[] data) {
        Accumulator accumulator = accumulatorCache.getIfPresent(groupId);
        if (accumulator == null) {
            throw new RuntimeException("Accumulator config not exist");
        }
        accumulator.appendData(data);
    }

    /**
     * 移除资源
     */
    public void remove(String groupId) {
        accumulatorCache.invalidate(groupId);
    }

    /**
     * 攒帧处理器
     */
    private class Accumulator {
        private final Object lock = new Object();
        private ByteBuf buffer;
        private final Queue<byte[]> pendingFrames = new ConcurrentLinkedQueue<>();
        private final Config config;
        private final Future<?> task;
        private final AtomicBoolean running = new AtomicBoolean(false);
        private final AtomicLong lastSendTimeMs = new AtomicLong(System.currentTimeMillis());
        private final int sendIntervalMs;
        private final Consumer<byte[]> frameConsumer;

        Accumulator(Config config, Consumer<byte[]> frameConsumer) {
            this.config = config;
            this.frameConsumer = frameConsumer;
            this.sendIntervalMs = calculateSendIntervalMs();
            this.buffer = Unpooled.buffer(Math.min(config.getSamplesPerSecond() * 2, MAX_BUFFER_CAPACITY));
            this.task = workerPool.submit(() -> {
                if (running.compareAndSet(false, true)) {
                    try {
                        while (running.get() && !Thread.currentThread().isInterrupted()) {
                            byte[] frameData = pendingFrames.poll();
                            if (frameData != null) {
                                sendFrame(frameData);
                            }
                        }
                    } catch (Exception e) {
                        log.error("Processing loop error", e);
                    } finally {
                        running.set(false);
                    }
                }
            });
        }

        /**
         * 基于音频参数计算每秒发送间隔: intervalMs = (sendInternalBytes / (samplesPerSecond × (bitsPerSample/8) × channels)) × 1000
         */
        int calculateSendIntervalMs() {
            double bytesPerSecond = config.getSamplesPerSecond() * (config.getBitsPerSample() / 8.0) * config.getChannels();
            double intervalMs = (config.getFrameSize() / bytesPerSecond) * 1000;
            return (int) Math.ceil(intervalMs);
        }

        void appendData(byte[] newData) {
            if (running.get()) {
                synchronized (lock) {
                    // 确保缓冲区容量足够
                    ensureCapacity(newData.length);
                    buffer.writeBytes(newData);
                    // 切割完整帧并加入待发送队列
                    cutCompleteFrames();
                }
            }
        }

        private void ensureCapacity(int required) {
            if (buffer.writableBytes() >= required) return;
            synchronized (lock) {
                int neededCapacity = buffer.writerIndex() + required;
                if (neededCapacity > MAX_BUFFER_CAPACITY) {
                    flushBuffer();
                    if (required > buffer.writableBytes()) {
                        throw new IllegalStateException("Exceed max buffer capacity: " + MAX_BUFFER_CAPACITY);
                    }
                } else {
                    int newCapacity = Math.min(neededCapacity * 2, MAX_BUFFER_CAPACITY);
                    ByteBuf newBuffer = Unpooled.buffer(newCapacity);
                    newBuffer.writeBytes(buffer);
                    buffer.release();
                    buffer = newBuffer;
                }
            }
        }

        private void cutCompleteFrames() {
            int frameSize = config.getFrameSize();
            int available = buffer.readableBytes();
            int numFrames = available / frameSize;

            for (int i = 0; i < numFrames; i++) {
                byte[] frame = new byte[frameSize];
                buffer.readBytes(frame);
                pendingFrames.add(frame);
            }

            if (buffer.readableBytes() > 0) {
                ByteBuf newBuffer = Unpooled.buffer(buffer.readableBytes());
                newBuffer.writeBytes(buffer);
                buffer.release();
                buffer = newBuffer;
            } else {
                buffer.clear();
            }
        }

        private void flushBuffer() {
            int readableBytes = buffer.readableBytes();
            if (readableBytes > 0 && config.isAllowPartialFlush()) {
                byte[] partialData = new byte[readableBytes];
                buffer.readBytes(partialData); // 读取残留数据
                log.info("==> 发送残留数据, frame queueSize: {}. remaining bytes: {}", pendingFrames.size(), readableBytes);
                // 发送残留数据
                sendFrame(partialData);
            }
            buffer.clear(); // 清空缓冲区
        }

        void forceFlush() {
            synchronized (lock) {
                flushBuffer();
            }
        }

        private void cleanup() {
            running.set(false);
            if (task != null) {
                task.cancel(false);
            }
        }

        private void sendFrame(byte[] data) {
            long elapsed = System.currentTimeMillis() - lastSendTimeMs.get();
            if (elapsed < sendIntervalMs) {
                if (!ThreadUtil.sleep(sendIntervalMs - elapsed)) {
                    Thread.currentThread().interrupt();
                }
            }
            try {
//                log.debug("==> Accumulator sendFrame size: {}", data.length);
                frameConsumer.accept(data);
            } catch (Exception e) {
                log.error("==> Accumulator [Send] data error", e);
            } finally {
                lastSendTimeMs.set(System.currentTimeMillis());
            }
        }
    }

    public static void main(String[] args) {
        Config config = Config.create()
                .channels(1)
                .bitsPerSample(16)
                .samplesPerSecond(16000)
                .frameSize(1280)
                .allowPartialFlush(true)
                .build();

        FrameAccumulator accumulator = new FrameAccumulator();
        accumulator.addConfig("seq", config, bytes -> System.err.println("bytes.length = " + bytes.length));

        // 模拟多个用户并发发送数据
        for (int i = 0; i < 100; i++) {
            accumulator.addFrame("seq", RandomUtil.randomBytes(RandomUtil.randomInt(1, 1024)));
        }
        System.err.println("全部发送完毕 ====");
        ThreadUtil.sleep(3000);
        accumulator.remove("seq");
//        accumulator.destroy();
    }
}
