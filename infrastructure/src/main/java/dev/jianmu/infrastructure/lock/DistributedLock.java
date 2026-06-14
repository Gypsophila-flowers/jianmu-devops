package dev.jianmu.infrastructure.lock;

import java.util.concurrent.locks.Lock;

/**
 * 分布式锁接口
 * <p>
 * 属于 infrastructure 模块 lock 子包，定义分布式锁的获取方式。
 * 支持 Redis 和本地两种实现。
 * </p>
 *
 * @author Daihw
 */
public interface DistributedLock {
    /**
     * 获取指定对象的锁
     *
     * @param object 锁标识对象
     * @return 对应的 Lock 实例
     */
    Lock getLock(Object object);
}
