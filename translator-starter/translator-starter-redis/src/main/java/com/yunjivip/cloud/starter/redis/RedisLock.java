package com.yunjivip.cloud.starter.redis;


import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.concurrent.TimeUnit;

/**
 * redissonLock工具类
 *
 * @author: X-TAN
 * @date: 2021-05-01 01:40
 */
@Slf4j
public class RedisLock {

    public RedisLock(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    private final RedissonClient redissonClient;

    private final String LOCK_PACKAGE = "LOCK_KEYS";

    private final String LOCK_PREFIX = "LOCK_";

    /**
     * 尝试加锁，加锁成功返回成功，否则失败！获取锁做多等待5秒，锁定最长时间1分钟
     *
     * @param lockName 锁名称
     * @return
     */
    public boolean acquire(String lockName) {
        return acquire(lockName, 5, 60);
    }

    /**
     * 尝试加锁，加锁成功返回成功，否则失败
     *
     * @param lockName    锁名称
     * @param waitSeconds 等待时间 (s)
     * @param lockSeconds 锁定时间 (s)
     * @return
     */
    public boolean acquire(String lockName, Integer waitSeconds, Integer lockSeconds) {
        //声明key对象
        String key = String.format("%s:%s%s", LOCK_PACKAGE, LOCK_PREFIX, lockName);
        //获取锁对象
        RLock lock = redissonClient.getLock(key);
        try {
            //尝试加锁，并且设置锁过期时间，防止死锁的产生
            return lock.tryLock(waitSeconds, lockSeconds, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            log.info("lockName: {}, 获取锁超时！", lockName);
        }
        log.info("lock: {}, 获取锁失败！", lockName);
        return Boolean.FALSE;
    }

    /**
     * 根据锁名称释放锁
     *
     * @param lockName 锁名称
     */
    public void release(String lockName) {
        //必须是和加锁时的同一个key
        String key = String.format("%s:%s%s", LOCK_PACKAGE, LOCK_PREFIX, lockName);
        //获取所对象
        RLock lock = redissonClient.getLock(key);
        //释放锁（解锁）
        lock.unlock();
        log.info("lock: {}, 释放锁", lockName);
    }
}
