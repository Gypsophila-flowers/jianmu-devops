package dev.jianmu.api.eventhandler;

import dev.jianmu.event.Subscriber;
import dev.jianmu.event.impl.WorkerDeferredResultClearEvent;
import dev.jianmu.infrastructure.worker.DeferredResultService;
import lombok.extern.slf4j.Slf4j;

/**
 * Worker延迟结果清理事件处理器
 * <p>
 * 属于api模块eventhandler包，处理Worker离线时清理其延迟响应结果的事件。
 * </p>
 *
 * @author Daihw
 */
@Slf4j
public class WorkerDeferredResultClearEventHandler implements Subscriber<WorkerDeferredResultClearEvent> {
    /** 延迟结果服务 */
    private final DeferredResultService deferredResultService;

    public WorkerDeferredResultClearEventHandler(DeferredResultService deferredResultService) {
        this.deferredResultService = deferredResultService;
    }

    /**
     * 订阅Worker延迟结果清理事件，清除指定Worker的延迟响应结果
     *
     * @param event Worker延迟结果清理事件
     */
    @Override
    public void subscribe(WorkerDeferredResultClearEvent event) {
        log.info("Get WorkerDeferredResultClearEvent here -------------------------");
        log.info(event.toString());
        this.deferredResultService.clearWorker(event.getWorkerId());
        log.info("-----------------------------------------------------");
    }
}
