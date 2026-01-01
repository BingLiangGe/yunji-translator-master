package com.yunjivip.cloud.core.loadbalance.strategy;

import com.yunjivip.cloud.core.loadbalance.KeyInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 所有可用 key 中按权重随机
 * <p>
 * Created by mike on 2025/06/09
 *
 * @see LoadBalanceStrategy
 */
public class RandomStrategy extends LoadBalanceStrategy {

    @Override
    public KeyInfo select(List<KeyInfo> keyList, long now, int maxUsage) {
        List<KeyInfo> weighted = new ArrayList<>();
        for (KeyInfo info : keyList) {
            if (isAvailable(info, now, maxUsage)) {
                for (int i = 0; i < info.getWeight(); i++) {
                    weighted.add(info);
                }
            }
        }
        if (weighted.isEmpty()) return null;
        return weighted.get(ThreadLocalRandom.current().nextInt(weighted.size()));
    }
}
