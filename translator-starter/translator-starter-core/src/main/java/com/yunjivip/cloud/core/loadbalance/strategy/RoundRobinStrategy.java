package com.yunjivip.cloud.core.loadbalance.strategy;

import com.yunjivip.cloud.core.loadbalance.KeyInfo;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 无权重，全部 key 轮流使用
 * <p>
 * Created by mike on 2025/06/09
 *
 * @see LoadBalanceStrategy
 */
public class RoundRobinStrategy extends LoadBalanceStrategy {
    private final AtomicInteger rrIndex = new AtomicInteger(0);

    @Override
    public KeyInfo select(List<KeyInfo> keyList, long now, int maxUsage) {
        int len = keyList.size();
        for (int i = 0; i < len; i++) {
            int index = rrIndex.getAndUpdate(n -> (n + 1) % len);
            KeyInfo info = keyList.get(index);
            if (isAvailable(info, now, maxUsage)) return info;
        }
        return null;
    }
}
