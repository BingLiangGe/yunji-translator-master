package com.yunjivip.cloud.core.loadbalance.strategy;

import com.yunjivip.cloud.core.loadbalance.KeyInfo;

import java.util.List;

public abstract class LoadBalanceStrategy {

    public abstract KeyInfo select(List<KeyInfo> keyList, long now, int maxUsage);

    protected boolean isAvailable(KeyInfo info, long now, int maxUsage) {
        return info.getUsage().get() < maxUsage && (now - info.getLastFailureTime()) >= 10_000;
    }
}
