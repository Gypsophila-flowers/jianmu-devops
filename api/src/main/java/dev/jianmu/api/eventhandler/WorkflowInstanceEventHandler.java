package dev.jianmu.api.eventhandler;

import dev.jianmu.application.command.WorkflowStartCmd;
import dev.jianmu.application.service.internal.AsyncTaskInstanceInternalApplication;
import dev.jianmu.application.service.internal.TaskInstanceInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInstanceInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInternalApplication;
import dev.jianmu.workflow.aggregate.process.WorkflowInstance;
import dev.jianmu.workflow.event.process.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 流程实例事件处理器
 * <p>
 * 属于api模块eventhandler包，监听流程实例的生命周期事件，包括流程初始化、启动、
 * 终止和结束等事件。负责将领域事件转发到应用层，驱动流程实例的执行和状态流转。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
@Slf4j
public class WorkflowInstanceEventHandler {
    /** 流程定义内部应用服务 */
    private final WorkflowInternalApplication workflowInternalApplication;
    /** 异步任务实例内部应用服务 */
    private final AsyncTaskInstanceInternalApplication asyncTaskInstanceInternalApplication;
    /** Spring事件发布器 */
    private final ApplicationEventPublisher publisher;
    /** 任务实例内部应用服务 */
    private final TaskInstanceInternalApplication taskInstanceInternalApplication;
    /** 流程实例内部应用服务 */
    private final WorkflowInstanceInternalApplication workflowInstanceInternalApplication;

    public WorkflowInstanceEventHandler(
            WorkflowInternalApplication workflowInternalApplication,
            AsyncTaskInstanceInternalApplication asyncTaskInstanceInternalApplication,
            ApplicationEventPublisher publisher,
            TaskInstanceInternalApplication taskInstanceInternalApplication,
            WorkflowInstanceInternalApplication workflowInstanceInternalApplication) {
        this.workflowInternalApplication = workflowInternalApplication;
        this.asyncTaskInstanceInternalApplication = asyncTaskInstanceInternalApplication;
        this.publisher = publisher;
        this.taskInstanceInternalApplication = taskInstanceInternalApplication;
        this.workflowInstanceInternalApplication = workflowInstanceInternalApplication;
    }

    /**
     * 处理流程实例聚合根事件，事务提交后发布领域事件
     *
     * @param workflowInstance 流程实例聚合根
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAggregateRootEvents(WorkflowInstance workflowInstance) {
        log.info("Get workflowInstance here -------------------------");
        workflowInstance.getUncommittedDomainEvents().forEach(event -> {
            log.info("publish {} here", event.getClass().getSimpleName());
            this.publisher.publishEvent(event);
        });
        workflowInstance.clear();
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理流程初始化事件，启动流程实例
     *
     * @param event 流程初始化事件
     */
    @Async
    @EventListener
    public void handleProcessInitializedEvent(ProcessInitializedEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get ProcessInitializedEvent here -------------------------");
        log.info(event.toString());
        // 执行流程实例
        this.workflowInstanceInternalApplication.start(event.getWorkflowRef(), event.getTriggerId());
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理流程启动事件，初始化流程实例并创建Volume任务
     *
     * @param event 流程启动事件
     */
    @Async
    @EventListener
    public void handleProcessStartedEvent(ProcessStartedEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get ProcessStartedEvent here -------------------------");
        log.info(event.toString());
        var workflowStartCmd = WorkflowStartCmd.builder()
                .triggerId(event.getTriggerId())
                .workflowRef(event.getWorkflowRef())
                .workflowVersion(event.getWorkflowVersion())
                .build();
        // 初始化流程实例
        this.workflowInternalApplication.init(workflowStartCmd);
        // 创建start、end任务
        this.taskInstanceInternalApplication.createVolumeTask(event.getTriggerId());
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理流程终止事件，终止异步任务并激活结束任务
     *
     * @param event 流程终止事件
     */
    @Async
    @EventListener
    public void handleProcessTerminatedEvent(ProcessTerminatedEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get ProcessTerminatedEvent here -------------------------");
        log.info(event.toString());
        this.asyncTaskInstanceInternalApplication.terminateByTriggerId(event.getTriggerId());
        this.taskInstanceInternalApplication.activeEndTask(event.getTriggerId());
        // 执行流程实例
        this.workflowInstanceInternalApplication.start(event.getWorkflowRef(), event.getTriggerId());
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理流程结束事件，激活结束任务
     *
     * @param event 流程结束事件
     */
    @Async
    @EventListener
    public void handleProcessEndedEvent(ProcessEndedEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get ProcessEndedEvent here -------------------------");
        log.info(event.toString());
        this.taskInstanceInternalApplication.activeEndTask(event.getTriggerId());
        // 执行流程实例
        this.workflowInstanceInternalApplication.start(event.getWorkflowRef(), event.getTriggerId());
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理流程未运行事件，激活结束任务
     *
     * @param event 流程未运行事件
     */
    @EventListener
    public void handleProcessNotRunningEvent(ProcessNotRunningEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get ProcessNotRunningEvent here -------------------------");
        log.info(event.toString());
        this.taskInstanceInternalApplication.activeEndTask(event.getTriggerId());
        // 执行流程实例
        this.workflowInstanceInternalApplication.start(event.getWorkflowRef(), event.getTriggerId());
        log.info("-----------------------------------------------------");
    }
}
