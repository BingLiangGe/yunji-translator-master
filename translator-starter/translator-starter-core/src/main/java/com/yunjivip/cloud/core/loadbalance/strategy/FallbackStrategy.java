package com.yunjivip.cloud.core.loadbalance.strategy;

import com.yunjivip.cloud.core.loadbalance.KeyInfo;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 失败兜底策略
 * <p>
 * Created by mike on 2025/06/16
 *
 * @see LoadBalanceStrategy
 */
@Slf4j
public class FallbackStrategy extends LoadBalanceStrategy {

    @Override
    public KeyInfo select(List<KeyInfo> keyList, long now, int maxUsage) {
        KeyInfo keyInfo = keyList.get(ThreadLocalRandom.current().nextInt(keyList.size()));
        log.warn("FallbackStrategy selected. key: {}, usage: {}", keyInfo.getKey(), keyInfo.getUsage());
        return keyInfo;
    }
}
