package dev.jianmu.api.eventhandler.local;

import dev.jianmu.api.eventhandler.WatchDeferredResultTerminateEventHandler;
import dev.jianmu.event.impl.WatchDeferredResultTerminateEvent;
import dev.jianmu.infrastructure.worker.DeferredResultService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 监听延迟结果终止事件处理器（本地实现）
 * <p>
 * 属于api模块eventhandler包local子包，当配置jianmu.event.type=local时激活（默认）。
 * 通过Spring本地事件机制处理，适用于单实例部署场景。
 * </p>
 *
 * @author Daihw
 */
@Component
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "local", matchIfMissing = true)
public class WatchDeferredResultTerminateEventHandlerImpl extends WatchDeferredResultTerminateEventHandler {
    /**
     * 构造函数
     *
     * @param deferredResultService 延迟结果服务
     */
    public WatchDeferredResultTerminateEventHandlerImpl(DeferredResultService deferredResultService) {
        super(deferredResultService);
    }

    @Async
    @EventListener
    @Override
    public void subscribe(WatchDeferredResultTerminateEvent event) {
        super.subscribe(event);
    }
}
