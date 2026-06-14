package dev.jianmu.api.eventhandler;

import dev.jianmu.application.command.WorkflowStartCmd;
import dev.jianmu.application.service.ProjectApplication;
import dev.jianmu.application.service.ProjectGroupApplication;
import dev.jianmu.application.service.TriggerApplication;
import dev.jianmu.application.service.internal.WorkflowInstanceInternalApplication;
import dev.jianmu.infrastructure.lock.DistributedLock;
import dev.jianmu.project.event.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 项目事件处理器
 * <p>
 * 属于api模块eventhandler包，监听项目创建、删除、移动和清理等事件，
 * 负责触发器管理、项目组移动和项目数据清理等操作。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
@Slf4j
public class ProjectEventHandler {
    /** 流程实例内部应用服务 */
    private final WorkflowInstanceInternalApplication workflowInstanceInternalApplication;
    /** 项目应用服务 */
    private final ProjectApplication projectApplication;
    /** 触发器应用服务 */
    private final TriggerApplication triggerApplication;
    /** 项目组应用服务 */
    private final ProjectGroupApplication projectGroupApplication;
    /** 分布式锁 */
    private final DistributedLock distributedLock;

    public ProjectEventHandler(
        WorkflowInstanceInternalApplication workflowInstanceInternalApplication,
        ProjectApplication projectApplication,
        TriggerApplication triggerApplication,
        ProjectGroupApplication projectGroupApplication,
        DistributedLock distributedLock
    ) {
        this.workflowInstanceInternalApplication = workflowInstanceInternalApplication;
        this.projectApplication = projectApplication;
        this.triggerApplication = triggerApplication;
        this.projectGroupApplication = projectGroupApplication;
        this.distributedLock = distributedLock;
    }

    /**
     * 处理触发器事件，创建流程实例
     *
     * @param triggerEvent 触发器事件
     */
    @EventListener
    public void handleTriggerEvent(TriggerEvent triggerEvent) {
        // 使用project id与WorkflowVersion作为triggerId,用于参数引用查询，参见WorkerApplication#getEnvironmentMap
        var cmd = WorkflowStartCmd.builder()
            .triggerId(triggerEvent.getTriggerId())
            .triggerType(triggerEvent.getTriggerType())
            .workflowRef(triggerEvent.getWorkflowRef())
            .workflowVersion(triggerEvent.getWorkflowVersion())
            .occurredTime(triggerEvent.getOccurredTime())
            .build();
        var lock = this.distributedLock.getLock(triggerEvent.getProjectId());
        lock.lock();
        try {
            this.workflowInstanceInternalApplication.create(cmd, triggerEvent.getProjectId());
        } finally {
            lock.unlock();
        }
    }

    /**
     * 处理Git仓库同步事件，同步项目DSL
     *
     * @param projectId 项目ID
     */
    @EventListener
    // TODO 不要直接用基本类型传递事件
    public void handleGitRepoSyncEvent(String projectId) {
        this.projectApplication.syncProject(projectId);
    }

    /**
     * 处理项目创建事件
     *
     * @param createdEvent 项目创建事件
     */
    @EventListener
    // 项目创建事件
    public void handleProjectCreate(CreatedEvent createdEvent) {
    }

    /**
     * 处理项目删除事件，删除关联的触发器
     *
     * @param deletedEvent 项目删除事件
     */
    @EventListener
    public void handleProjectDelete(DeletedEvent deletedEvent) {
        // 项目删除事件, 删除相关的Trigger
        this.triggerApplication.deleteByProjectId(deletedEvent.getProjectId());
    }

    /**
     * 处理项目移动事件，将项目移至目标项目组
     *
     * @param movedEvent 项目移动事件
     */
    @TransactionalEventListener
    public void handleGroupUpdate(MovedEvent movedEvent) {
        // 移动项目到项目组事件
        this.projectGroupApplication.moveProject(movedEvent.getProjectId(), movedEvent.getProjectGroupId());
    }

    /**
     * 处理项目清理事件，事务提交后异步清理项目数据
     *
     * @param event 项目清理事件
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlerFileDelete(TrashEvent event) {
        // 清理项目数据
        this.projectApplication.trashProject(event.getProjectId());
    }
}
