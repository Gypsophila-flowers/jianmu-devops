package dev.jianmu.api.eventhandler.local;

import dev.jianmu.api.eventhandler.WorkerDeferredResultClearEventHandler;
import dev.jianmu.event.impl.WorkerDeferredResultClearEvent;
import dev.jianmu.infrastructure.worker.DeferredResultService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Worker延迟结果清理事件处理器（本地实现）
 * <p>
 * 属于api模块eventhandler包local子包，当配置jianmu.event.type=local时激活（默认）。
 * 通过Spring本地事件机制处理，适用于单实例部署场景。
 * </p>
 *
 * @author Daihw
 */
@Component
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "local", matchIfMissing = true)
public class WorkerDeferredResultClearEventHandlerImpl extends WorkerDeferredResultClearEventHandler {
    /**
     * 构造函数
     *
     * @param deferredResultService 延迟结果服务
     */
    public WorkerDeferredResultClearEventHandlerImpl(DeferredResultService deferredResultService) {
        super(deferredResultService);
    }

    @Async
    @EventListener
    @Override
    public void subscribe(WorkerDeferredResultClearEvent event) {
        super.subscribe(event);
    }
}
