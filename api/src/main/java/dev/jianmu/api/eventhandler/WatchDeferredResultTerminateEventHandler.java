package dev.jianmu.api.eventhandler;

import dev.jianmu.event.Subscriber;
import dev.jianmu.event.impl.WatchDeferredResultTerminateEvent;
import dev.jianmu.infrastructure.worker.DeferredResultService;
import lombok.extern.slf4j.Slf4j;

/**
 * 监听延迟结果终止事件处理器
 * <p>
 * 属于api模块eventhandler包，处理任务终止时通知Worker停止监听的事件。
 * </p>
 *
 * @author Daihw
 */
@Slf4j
public class WatchDeferredResultTerminateEventHandler implements Subscriber<WatchDeferredResultTerminateEvent> {
    /** 延迟结果服务 */
    private final DeferredResultService deferredResultService;

    public WatchDeferredResultTerminateEventHandler(DeferredResultService deferredResultService) {
        this.deferredResultService = deferredResultService;
    }

    /**
     * 订阅任务终止事件，终止Worker的延迟响应结果
     *
     * @param event 任务终止事件
     */
    @Override
    public void subscribe(WatchDeferredResultTerminateEvent event) {
        log.info("Get WatchDeferredResultTerminateEvent here -------------------------");
        log.info(event.toString());
        this.deferredResultService.terminateDeferredResult(event.getWorkerId(), event.getBusinessId());
        log.info("-----------------------------------------------------");
    }
}
