package dev.jianmu.api.eventhandler;

import dev.jianmu.application.command.ActivateNodeCmd;
import dev.jianmu.application.command.AsyncTaskActivatingCmd;
import dev.jianmu.application.command.SkipNodeCmd;
import dev.jianmu.application.service.internal.AsyncTaskInstanceInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInstanceInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInternalApplication;
import dev.jianmu.workflow.aggregate.definition.Workflow;
import dev.jianmu.workflow.event.definition.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 流程定义事件处理器
 * <p>
 * 属于api模块eventhandler包，监听流程定义相关事件，包括节点激活、
 * 异步任务激活、节点成功、节点跳过和流程结束等事件。
 * 驱动流程节点的执行和状态流转。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
@Slf4j
public class WorkflowEventHandler {
    /** 流程定义内部应用服务 */
    private final WorkflowInternalApplication workflowInternalApplication;
    /** 流程实例内部应用服务 */
    private final WorkflowInstanceInternalApplication workflowInstanceInternalApplication;
    /** 异步任务实例内部应用服务 */
    private final AsyncTaskInstanceInternalApplication asyncTaskInstanceInternalApplication;
    /** Spring事件发布器 */
    private final ApplicationEventPublisher publisher;

    public WorkflowEventHandler(
            WorkflowInternalApplication workflowInternalApplication,
            WorkflowInstanceInternalApplication workflowInstanceInternalApplication,
            AsyncTaskInstanceInternalApplication asyncTaskInstanceInternalApplication,
            ApplicationEventPublisher publisher
    ) {
        this.workflowInternalApplication = workflowInternalApplication;
        this.workflowInstanceInternalApplication = workflowInstanceInternalApplication;
        this.asyncTaskInstanceInternalApplication = asyncTaskInstanceInternalApplication;
        this.publisher = publisher;
    }

    /**
     * 处理流程定义聚合根事件，事务提交后发布领域事件
     *
     * @param workflow 流程定义聚合根
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleProcessEvents(Workflow workflow) {
        log.info("Get Workflow Events here -------------------------");
        workflow.getUncommittedDomainEvents().forEach(event -> {
            log.info("publish {} here", event.getClass().getSimpleName());
            this.publisher.publishEvent(event);
        });
        workflow.clear();
        log.info("-----------------------------------------------------");
    }

    /**
     * 处理流程异常事件，事务回滚时终止流程实例
     *
     * @param event 流程异常事件
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void handleWorkflowException(WorkflowErrorEvent event) {
        log.info("Get WorkflowErrorEvent here, because something wrong -------------------------");
        log.info(event.toString());
        this.workflowInstanceInternalApplication.terminateByTriggerId(event.getTriggerId());
    }

    /**
     * 处理流程启动事件
     *
     * @param event 流程启动事件
     */
    @EventListener
    public void handleWorkflowStartEvent(WorkflowStartEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get WorkflowStartEvent here -------------------------");
        log.info(event.toString());
        log.info("handle WorkflowStartEvent end-----------------------------------------------------");
    }

    /**
     * 处理节点激活事件，激活流程节点
     *
     * @param event 节点激活事件
     */
    @Async
    @EventListener
    public void handleNodeActivatingEvent(NodeActivatingEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get NodeActivatingEvent here -------------------------");
        log.info(event.toString());
        var cmd = ActivateNodeCmd.builder()
                .triggerId(event.getTriggerId())
                .workflowRef(event.getWorkflowRef())
                .workflowVersion(event.getWorkflowVersion())
                .nodeRef(event.getNodeRef())
                .sender(event.getSender())
                .build();
        this.workflowInstanceInternalApplication.statusCheck(event.getTriggerId());
        this.workflowInternalApplication.activateNode(cmd);
        log.info("handle NodeActivatingEvent end-----------------------------------------------------");
    }

    /**
     * 处理异步任务激活事件，激活异步任务实例
     *
     * @param event 异步任务激活事件
     */
    @Async
    @EventListener
    public void handleAsyncTaskActivatingEvent(AsyncTaskActivatingEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get AsyncTaskActivatingEvent here -------------------------");
        log.info(event.toString());
        var cmd = AsyncTaskActivatingCmd.builder()
                .triggerId(event.getTriggerId())
                .workflowRef(event.getWorkflowRef())
                .workflowVersion(event.getWorkflowVersion())
                .asyncTaskRef(event.getNodeRef())
                .asyncTaskType(event.getNodeType())
                .version(event.getVersion())
                .build();
        this.asyncTaskInstanceInternalApplication.activate(cmd);
        log.info("handle AsyncTaskActivatingEvent end-----------------------------------------------------");
    }

    /**
     * 处理节点成功事件，通知异步任务实例节点执行成功
     *
     * @param event 节点成功事件
     */
    @Async
    @EventListener
    public void handleNodeSucceedEvent(NodeSucceedEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get NodeSucceedEvent here -------------------------");
        log.info(event.toString());
        this.asyncTaskInstanceInternalApplication.nodeSucceed(event.getTriggerId(), event.getNodeRef(), event.getNextTarget(), event.getVersion());
        log.info("handle NodeSucceedEvent end-----------------------------------------------------");
    }

    /**
     * 处理节点跳过事件，跳过指定节点
     *
     * @param event 节点跳过事件
     */
    @Async
    @EventListener
    public void handleNodeSkipEvent(NodeSkipEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get NodeSkipEvent here -------------------------");
        log.info(event.toString());
        var cmd = SkipNodeCmd.builder()
                .triggerId(event.getTriggerId())
                .workflowRef(event.getWorkflowRef())
                .workflowVersion(event.getWorkflowVersion())
                .nodeRef(event.getNodeRef())
                .sender(event.getSender())
                .build();
        this.workflowInternalApplication.skipNode(cmd);
        log.info("handle NodeSkipEvent end-----------------------------------------------------");
    }

    /**
     * 处理流程结束事件，结束流程实例
     *
     * @param event 流程结束事件
     */
    @Async
    @EventListener
    public void handleWorkflowEndEvent(WorkflowEndEvent event) {
        MDC.put("triggerId", event.getTriggerId());
        log.info("Get WorkflowEndEvent here -------------------------");
        log.info(event.toString());
        this.workflowInstanceInternalApplication.end(event.getTriggerId());
        log.info("handle WorkflowEndEvent end-----------------------------------------------------");
    }
}
