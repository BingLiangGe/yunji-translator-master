package com.yunjivip.cloud.core.loadbalance;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * KeyInfo
 * <p>
 * Created by mike on 2025/06/16
 */
@Slf4j
public class KeyInfo {
    @Getter
    private final String key;
    @Getter
    private final int weight;
    private final Runnable release;
    @Getter
    private final AtomicInteger usage = new AtomicInteger(0);
    @Getter
    private final AtomicInteger failures = new AtomicInteger(0);
    @Getter @Setter
    private volatile long lastFailureTime = 0L;

    public KeyInfo(String key, int weight, Runnable release) {
        this.key = key;
        this.weight = weight;
        this.release = release;
    }

    public KeyInfo(String key) {
        this.key = key;
        this.weight = 1;
        this.release = () -> {};
    }

    /**
     * 释放key
     */
    public void release() {
        try {
            release.run();
        }  catch (Exception e) {
            log.error("release key failed, key: {}", key, e);
        }
    }
}
