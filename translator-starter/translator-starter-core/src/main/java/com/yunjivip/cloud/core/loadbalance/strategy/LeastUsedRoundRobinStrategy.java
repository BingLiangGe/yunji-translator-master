package com.yunjivip.cloud.core.loadbalance.strategy;

import com.yunjivip.cloud.core.loadbalance.KeyInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * usage 最小的 key 中轮流选
 * <p>
 * Created by mike on 2025/06/09
 *
 * @see LoadBalanceStrategy
 */
public class LeastUsedRoundRobinStrategy extends LoadBalanceStrategy {
    private final AtomicInteger index = new AtomicInteger(0);

    @Override
    public KeyInfo select(List<KeyInfo> keyList, long now, int maxUsage) {
        List<KeyInfo> candidates = new ArrayList<>();
        int minUsage = Integer.MAX_VALUE;
        for (KeyInfo info : keyList) {
            if (!isAvailable(info, now, maxUsage)) continue;
            int usage = info.getUsage().get();
            if (usage < minUsage) {
                candidates.clear();
                candidates.add(info);
                minUsage = usage;
            } else if (usage == minUsage) {
                candidates.add(info);
            }
        }

        if (candidates.isEmpty()) return null;
        int idx = index.getAndUpdate(i -> (i + 1) % candidates.size());
        return candidates.get(idx);
    }
}
