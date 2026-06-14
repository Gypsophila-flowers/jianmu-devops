package dev.jianmu.infrastructure.lock.impl;

import dev.jianmu.infrastructure.lock.DistributedLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 本地锁实现
 * <p>
 * 属于 infrastructure 模块 lock.impl 子包，当事件类型配置为 "local" 时生效（默认）。
 * 使用 ConcurrentHashMap 和 ReentrantLock 实现本地锁。
 * </p>
 *
 * @author Daihw
 */
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "local", matchIfMissing = true)
@Component
public class LocalLock implements DistributedLock {
    /** 本地锁映射表，键为锁标识对象，值为对应的可重入锁 */
    private static final Map<Object, Lock> PROJECT_LOCK_MAP = new ConcurrentHashMap<>();

    /**
     * 根据标识对象获取本地可重入锁
     *
     * @param object 锁标识对象
     * @return 对应的 ReentrantLock 实例
     */
    @Override
    public Lock getLock(Object object) {
        PROJECT_LOCK_MAP.putIfAbsent(object, new ReentrantLock());
        return PROJECT_LOCK_MAP.get(object);
    }
}
