package dev.jianmu.api.eventhandler.redis;

import dev.jianmu.api.eventhandler.WatchDeferredResultTerminateEventHandler;
import dev.jianmu.event.impl.WatchDeferredResultTerminateEvent;
import dev.jianmu.infrastructure.redis.RedisSubscriber;
import dev.jianmu.infrastructure.redis.annotation.RedisEventListener;
import dev.jianmu.infrastructure.worker.DeferredResultService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 监听延迟结果终止事件处理器（Redis实现）
 * <p>
 * 属于api模块eventhandler包redis子包，当配置jianmu.event.type=redis时激活。
 * 通过Redis发布订阅机制跨实例传播事件，适用于多实例部署场景。
 * </p>
 *
 * @author Daihw
 */
@Component
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "redis")
public class WatchDeferredResultTerminateEventHandlerImpl extends WatchDeferredResultTerminateEventHandler implements RedisSubscriber<WatchDeferredResultTerminateEvent> {
    /**
     * 构造函数
     *
     * @param deferredResultService 延迟结果服务
     */
    public WatchDeferredResultTerminateEventHandlerImpl(DeferredResultService deferredResultService) {
        super(deferredResultService);
    }

    @RedisEventListener
    @Override
    public void subscribe(WatchDeferredResultTerminateEvent event) {
        super.subscribe(event);
    }
}
