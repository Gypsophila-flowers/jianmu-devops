package dev.jianmu.infrastructure.lock.impl;

import dev.jianmu.infrastructure.lock.DistributedLock;
import jakarta.annotation.Resource;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.concurrent.locks.Lock;

/**
 * 基于 Redisson 的分布式锁实现
 * <p>
 * 属于 infrastructure 模块 lock.impl 子包，当事件类型配置为 "redis" 时生效。
 * 使用 Redisson 客户端获取分布式锁。
 * </p>
 *
 * @author Daihw
 */
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "redis")
@Component
public class RedissonLock implements DistributedLock {
    /** Redisson 客户端，用于获取分布式锁 */
    @Resource
    private RedissonClient redissonClient;

    /**
     * 根据标识对象获取 Redisson 分布式锁
     *
     * @param object 锁标识对象
     * @return Redisson 分布式锁实例
     */
    @Override
    public Lock getLock(Object object) {
        return redissonClient.getLock(object.toString());
    }
}
