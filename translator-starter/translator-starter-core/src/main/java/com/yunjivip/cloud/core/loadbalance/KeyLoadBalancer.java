package com.yunjivip.cloud.core.loadbalance;

import com.yunjivip.cloud.core.loadbalance.strategy.*;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * key 负载均衡选择
 * <p>
 * Created by mike on 2025/06/09
 *
 * @see LoadBalanceStrategy
 */
@Slf4j
public class KeyLoadBalancer {

    public static final LoadBalanceStrategy FALLBACK_STRATEGY = new FallbackStrategy();
    public static final LoadBalanceStrategy RANDOM = new RandomStrategy();
    public static final LoadBalanceStrategy ROUND_ROBIN = new RoundRobinStrategy();
    public static final LoadBalanceStrategy LEAST_USED = new LeastUsedStrategy();
    public static final LoadBalanceStrategy LEAST_USED_ROUND_ROBIN = new LeastUsedRoundRobinStrategy();

    public static KeyLoadBalancer load(String[] keys, int maxUsage, LoadBalanceStrategy strategy) {
        return new KeyLoadBalancer(keys, null, maxUsage, strategy);
    }

    public static KeyLoadBalancer load(Map<String, Integer> keyWithWeights, int maxUsage, LoadBalanceStrategy strategy) {
        return new KeyLoadBalancer(keyWithWeights.keySet().toArray(new String[0]),
                keyWithWeights.values().toArray(new Integer[0]), maxUsage, strategy);
    }

    private final ConcurrentHashMap<String, KeyInfo> keyMap = new ConcurrentHashMap<>();
    private final List<KeyInfo> keyList = new CopyOnWriteArrayList<>();
    private final int maxUsage;
    private final LoadBalanceStrategy strategy;
    private final int failureThreshold = 5;

    public KeyLoadBalancer(String[] keys, Integer[] weights, int maxUsage, LoadBalanceStrategy strategy) {
        this.maxUsage = maxUsage;
        this.strategy = strategy;
        for (int i = 0; i < keys.length; i++) {
            addKey(keys[i], weights != null ? weights[i] : 1);
        }
    }

    public void addKey(String key, Integer weight) {
        KeyInfo info = new KeyInfo(key, weight == null ? 1 : weight, () -> KeyLoadBalancer.this.releaseKey(key));
        keyMap.put(key, info);
        keyList.add(info);
    }

    public void removeKey(String key) {
        KeyInfo info = keyMap.remove(key);
        if (info != null) keyList.remove(info);
    }

    private KeyInfo getFallbackKey() {
        return FALLBACK_STRATEGY.select(keyList, -1, maxUsage);
    }

    public KeyInfo acquireKey() {
        long now = System.currentTimeMillis();
        KeyInfo selected = strategy.select(keyList, now, maxUsage);
        if (selected == null) {
            log.warn("[{}] selected key is null, will use fallback", strategy.getClass().getSimpleName());
            return getFallbackKey();
        }
        while (true) {
            int current = selected.getUsage().get();
            if (current >= maxUsage) {
                log.warn("[{}], currentUsage: {}, maxUsage: {} selected key is null, will use fallback",
                        strategy.getClass().getSimpleName(), current, maxUsage);
                return getFallbackKey();
            }
            if (selected.getUsage().compareAndSet(current, current + 1)) {
                return selected;
            }
        }
    }

    private void releaseKey(String key) {
        KeyInfo info = keyMap.get(key);
        if (info != null) {
            while (true) {
                int current = info.getUsage().get();
                if (current <= 0) break;
                if (info.getUsage().compareAndSet(current, current - 1)) break;
            }
        }
    }

    public void markFailure(String key) {
        KeyInfo info = keyMap.get(key);
        if (info != null) {
            int fails = info.getFailures().incrementAndGet();
            if (fails >= failureThreshold) {
                info.setLastFailureTime(System.currentTimeMillis());
                info.getFailures().set(0);
            }
        }
    }

    public int getUsage(String key) {
        KeyInfo info = keyMap.get(key);
        return info != null ? info.getUsage().get() : -1;
    }

    public Map<String, Integer> getKeyUsages() {
        Map<String, Integer> keyUsages = new HashMap<>();
        keyMap.forEach((s, key) -> {
            keyUsages.put(s, key.getUsage().get());
        });
        return keyUsages;
    }
}
