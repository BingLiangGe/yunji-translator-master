package com.yunjivip.cloud.core.loadbalance.strategy;

import com.yunjivip.cloud.core.loadbalance.KeyInfo;

import java.util.List;

/**
 * 总选 usage 最小的第一个 key（有顺序偏好）
 * <p>
 * Created by mike on 2025/06/09
 *
 * @see LoadBalanceStrategy
 */
public class LeastUsedStrategy extends LoadBalanceStrategy {

    @Override
    public KeyInfo select(List<KeyInfo> keyList, long now, int maxUsage) {
        KeyInfo best = null;
        int minUsage = Integer.MAX_VALUE;
        for (KeyInfo info : keyList) {
            if (!isAvailable(info, now, maxUsage)) continue;
            int usage = info.getUsage().get();
            if (usage < minUsage) {
                minUsage = usage;
                best = info;
            }
        }
        return best;
    }
}
