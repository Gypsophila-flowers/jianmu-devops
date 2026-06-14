package dev.jianmu.api.eventhandler;

import dev.jianmu.application.command.NextNodeCmd;
import dev.jianmu.application.command.TaskActivatingCmd;
import dev.jianmu.application.service.internal.TaskInstanceInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInstanceInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInternalApplication;
import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import dev.jianmu.workflow.event.process.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 异步任务实例事件处理器
 * <p>
 * 属于api模块eventhandler包，监听异步任务实例的生命周期事件，包括任务激活、
 * 重试、终止、运行、成功、忽略和挂起等事件。驱动任务实例的创建和流程的推进。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
@Slf4j
public class AsyncTaskInstanceEventHandler {
    /** 流程实例内部应用服务 */
    private final WorkflowInstanceInternalApplication workflowInstanceInternalApplication;
    /** 流程定义内部应用服务 */
    private final WorkflowInternalApplication workflowInternalApplication;
    /** 任务实例内部应用服务 */
    private final TaskInstanceInternalApplication taskInstanceInternalApplication;
    /** Spring事件发布器 */
    private final ApplicationEventPublisher publisher;

    public AsyncTaskInstanceEventHandler(
            WorkflowInstanceInternalApplication workflowInstanceInternalApplication,
            WorkflowInternalApplication workflowInternalApplication,
            TaskInstanceInternalApplication taskInstanceInternalApplication,
            ApplicationEventPublisher publisher
    ) {
        this.workflowInstanceInternalApplication = workflowInstanceInternalApplication;
        this.workflowInternalApplication = workflowInternalApplication;
        this.taskInstanceInternalApplication = taskInstanceInternalApplication;
        this.publisher = publisher;
    }

    /**
     * 处理异步任务实例聚合根事件，事务提交后发布领域事件
     *
     * @param asyncTaskInstance 异步任务实例聚合根
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAggregateRootEvents(AsyncTaskInstance asyncTaskInstance) {
        log.info("Get AsyncTaskInstance here -------------------------");
        asyncTaskInstance.getUncommittedDomainEvents().forEach(event -> {
            log.info("publish {} here", event.getClass().getSimpleName());
            this.publisher.publishEvent(event);
        });
        asyncTaskInstance.clear();
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理任务激活事件，创建任务实例，支持死锁重试
     *
     * @param event 任务激活事件
     */
    @Retryable(
            value = {DeadlockLoserDataAccessException.class, CannotAcquireLockException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000L, multiplier = 2),
            listeners = "retryListener"
    )
    @Async
    @EventListener
    public void handleTaskActivatingEvent(TaskActivatingEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get TaskActivatingEvent here -------------------------");
        log.info(event.toString());
        var cmd = TaskActivatingCmd.builder()
                .workflowRef(event.getWorkflowRef())
                .workflowVersion(event.getWorkflowVersion())
                .workflowInstanceId(event.getWorkflowInstanceId())
                .triggerId(event.getTriggerId())
                .nodeRef(event.getNodeRef())
                .nodeType(event.getNodeType())
                .asyncTaskInstanceId(event.getAsyncTaskInstanceId())
                .build();
        this.taskInstanceInternalApplication.create(cmd);
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理任务重试事件，重新创建任务实例
     *
     * @param event 任务重试事件
     */
    @Async
    @EventListener
    public void handleTaskRetryEvent(TaskRetryEvent event) {
        log.info("Get TaskRetryEvent here -------------------------");
        var cmd = TaskActivatingCmd.builder()
                .workflowRef(event.getWorkflowRef())
                .workflowVersion(event.getWorkflowVersion())
                .workflowInstanceId(event.getWorkflowInstanceId())
                .triggerId(event.getTriggerId())
                .nodeRef(event.getNodeRef())
                .nodeType(event.getNodeType())
                .asyncTaskInstanceId(event.getAsyncTaskInstanceId())
                .build();
        log.info(event.toString());
        this.taskInstanceInternalApplication.create(cmd);
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理任务终止事件，终止指定任务实例
     *
     * @param event 任务终止事件
     */
    @Async
    @EventListener
    public void handleTaskTerminatingEvent(TaskTerminatingEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get TaskTerminatingEvent here -------------------------");
        log.info(event.toString());
        this.taskInstanceInternalApplication.terminate(event.getAsyncTaskInstanceId());
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理任务运行中事件，恢复流程实例执行
     *
     * @param event 任务运行中事件
     */
    @Async
    @EventListener
    public void handleTaskRunningEvent(TaskRunningEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get TaskRunningEvent here -------------------------");
        log.info(event.toString());
        this.workflowInstanceInternalApplication.resume(event.getWorkflowInstanceId(), event.getNodeRef());
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理任务成功事件，驱动流程进入下一节点
     *
     * @param event 任务成功事件
     */
    @Async
    @EventListener
    public void handleTaskSucceededEvent(TaskSucceededEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get TaskSucceededEvent here -------------------------");
        log.info(event.toString());
        var cmd = NextNodeCmd.builder()
                .triggerId(event.getTriggerId())
                .workflowRef(event.getWorkflowRef())
                .workflowVersion(event.getWorkflowVersion())
                .nodeRef(event.getNodeRef())
                .build();
        this.workflowInternalApplication.next(cmd);
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理任务忽略事件，驱动流程进入下一节点
     *
     * @param event 任务忽略事件
     */
    @Async
    @EventListener
    public void handleTaskIgnoredEvent(TaskIgnoredEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get TaskIgnoredEvent here -------------------------");
        log.info(event.toString());
        var cmd = NextNodeCmd.builder()
                .triggerId(event.getTriggerId())
                .workflowRef(event.getWorkflowRef())
                .workflowVersion(event.getWorkflowVersion())
                .nodeRef(event.getNodeRef())
                .build();
        this.workflowInternalApplication.next(cmd);
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理任务挂起事件，挂起流程实例
     *
     * @param event 任务挂起事件
     */
    @Async
    @EventListener
    public void handleTaskSuspendedEvent(TaskSuspendedEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get TaskSuspendedEvent here -------------------------");
        log.info(event.toString());
        this.workflowInstanceInternalApplication.suspend(event.getWorkflowInstanceId());
        log.info("-----------------------------------------------------");
    }
}
