package dev.jianmu.api.eventhandler;

import dev.jianmu.api.mapper.TaskResultMapper;
import dev.jianmu.application.service.CacheApplication;
import dev.jianmu.application.service.internal.AsyncTaskInstanceInternalApplication;
import dev.jianmu.application.service.internal.TaskInstanceInternalApplication;
import dev.jianmu.application.service.internal.WorkerInternalApplication;
import dev.jianmu.application.service.internal.WorkflowInstanceInternalApplication;
import dev.jianmu.infrastructure.storage.MonitoringFileService;
import dev.jianmu.infrastructure.worker.event.TaskFailedEvent;
import dev.jianmu.infrastructure.worker.event.TaskFinishedEvent;
import dev.jianmu.infrastructure.worker.event.TaskRunningEvent;
import dev.jianmu.task.event.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 任务实例事件处理器
 * <p>
 * 属于api模块eventhandler包，监听任务实例的生命周期事件，包括任务完成、运行中、
 * 失败等Worker状态事件，以及任务创建、等待、运行、成功、失败和调度失败等流程事件。
 * 负责任务状态的同步和流程上下文的通知。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
public class TaskInstanceEventHandler {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(TaskInstanceEventHandler.class);
    /** 任务实例内部应用服务 */
    private final TaskInstanceInternalApplication taskInstanceInternalApplication;
    /** 异步任务实例内部应用服务 */
    private final AsyncTaskInstanceInternalApplication asyncTaskInstanceInternalApplication;
    /** Worker内部应用服务 */
    private final WorkerInternalApplication workerInternalApplication;
    /** 流程实例内部应用服务 */
    private final WorkflowInstanceInternalApplication workflowInstanceInternalApplication;
    /** 日志文件监控服务 */
    private final MonitoringFileService monitoringFileService;
    /** 缓存应用服务 */
    private final CacheApplication cacheApplication;

    public TaskInstanceEventHandler(
            TaskInstanceInternalApplication taskInstanceInternalApplication,
            AsyncTaskInstanceInternalApplication asyncTaskInstanceInternalApplication,
            WorkerInternalApplication workerInternalApplication,
            WorkflowInstanceInternalApplication workflowInstanceInternalApplication,
            MonitoringFileService monitoringFileService,
            CacheApplication cacheApplication
    ) {
        this.taskInstanceInternalApplication = taskInstanceInternalApplication;
        this.asyncTaskInstanceInternalApplication = asyncTaskInstanceInternalApplication;
        this.workerInternalApplication = workerInternalApplication;
        this.workflowInstanceInternalApplication = workflowInstanceInternalApplication;
        this.monitoringFileService = monitoringFileService;
        this.cacheApplication = cacheApplication;
    }

    /**
     * 处理Worker任务完成事件，同步任务执行结果
     *
     * @param taskFinishedEvent 任务完成事件
     */
    @EventListener
    public void handleTaskFinishedEvent(TaskFinishedEvent taskFinishedEvent) {
        // Worker执行状态事件通知任务上下文
        // TODO 运行状态需同步通知调度逻辑
        MDC.put("triggerId", taskFinishedEvent.getTriggerId());
        var taskResultDto = TaskResultMapper.INSTANCE.toTaskResultDto(taskFinishedEvent);
        if (taskResultDto.isSucceeded()) {
            this.taskInstanceInternalApplication.executeSucceeded(
                    taskResultDto.getTaskInstanceId(), taskResultDto.getResultFile()
            );
        } else {
            this.taskInstanceInternalApplication.executeFailed(taskResultDto.getTaskInstanceId());
        }
        this.monitoringFileService.clearCallbackByLogId(taskFinishedEvent.getTaskId());
    }

    /**
     * 处理Worker任务运行中事件
     *
     * @param taskRunningEvent 任务运行中事件
     */
    @EventListener
    public void handleTaskRunningEvent(TaskRunningEvent taskRunningEvent) {
        // Worker执行状态事件通知任务上下文
        // TODO 运行状态需同步通知调度逻辑
        this.taskInstanceInternalApplication.running(taskRunningEvent.getTaskId());
    }

    /**
     * 处理Worker任务失败事件
     *
     * @param taskFailedEvent 任务失败事件
     */
    @EventListener
    public void handleTaskFailedEvent(TaskFailedEvent taskFailedEvent) {
        // Worker执行状态事件通知任务上下文
        // TODO 运行状态需同步通知调度逻辑
        MDC.put("triggerId", taskFailedEvent.getTriggerId());
        logger.info("task {} is failed, due to: {}", taskFailedEvent.getTaskId(), taskFailedEvent.getErrorMsg());
        this.taskInstanceInternalApplication.executeFailed(taskFailedEvent.getTaskId());
        this.monitoringFileService.clearCallbackByLogId(taskFailedEvent.getTaskId());
    }

    /**
     * 处理任务实例创建事件，事务提交后分发任务给Worker
     *
     * @param event 任务实例创建事件
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTaskInstanceEvent(TaskInstanceCreatedEvent event) {
        // 任务上下文抛出事件通知Worker
        MDC.put("triggerId", event.getTriggerId());
        this.workerInternalApplication.dispatchTask(event);
        logger.info("Task instance id: {}  ref: {} is running", event.getTaskInstanceId(), event.getAsyncTaskRef());
    }

    /**
     * 处理任务实例等待事件，通知流程上下文任务进入等待状态
     *
     * @param event 任务实例等待事件
     */
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handleTaskInstanceWaitingEvent(TaskInstanceWaitingEvent event) {
        // 任务上下文抛出事件通知流程上下文
        MDC.put("triggerId", event.getTriggerId());
        logger.info("get TaskInstanceWaitingEvent: {}", event);
        this.asyncTaskInstanceInternalApplication.waiting(event.getBusinessId());
    }

    /**
     * 处理任务实例运行中事件，通知流程上下文任务正在运行
     *
     * @param event 任务实例运行中事件
     */
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handleTaskInstanceRunningEvent(TaskInstanceRunningEvent event) {
        // 任务上下文抛出事件通知流程上下文
        MDC.put("triggerId", event.getTriggerId());
        logger.info("get TaskInstanceRunningEvent: {}", event);
        this.asyncTaskInstanceInternalApplication.run(event.getBusinessId());
    }

    /**
     * 处理任务实例成功事件，通知流程上下文任务执行成功
     *
     * @param event 任务实例成功事件
     */
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handleTaskInstanceSucceedEvent(TaskInstanceSucceedEvent event) {
        // 任务上下文抛出事件通知流程上下文
        MDC.put("triggerId", event.getTriggerId());
        logger.info("get TaskInstanceSucceedEvent: {}", event);
        if (event.isVolume()) {
            this.cacheApplication.executeSucceeded(event.getTaskInstanceId());
        }
        if (event.isCache()) {
            return;
        }
        this.asyncTaskInstanceInternalApplication.succeed(event.getBusinessId());
    }

    /**
     * 处理任务实例失败事件，通知流程上下文任务执行失败
     *
     * @param event 任务实例失败事件
     */
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handleTaskInstanceFailedEvent(TaskInstanceFailedEvent event) {
        // 任务上下文抛出事件通知流程上下文
        MDC.put("triggerId", event.getTriggerId());
        logger.info("get TaskInstanceFailedEvent: {}", event);
        if (event.isVolume()) {
            this.cacheApplication.executeFailed(event.getTaskInstanceId());
        }
        if (event.isCache()) {
            return;
        }
        this.asyncTaskInstanceInternalApplication.stop(event.getTriggerId(), event.getBusinessId());
    }

    /**
     * 处理任务实例调度失败事件，终止关联的流程实例
     *
     * @param event 任务实例调度失败事件
     */
    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    public void handleTaskInstanceDispatchFailedEvent(TaskInstanceDispatchFailedEvent event) {
        // 任务上下文抛出事件通知流程上下文
        MDC.put("triggerId", event.getTriggerId());
        logger.info("get TaskInstanceDispatchFailedEvent: {}", event);
        this.workflowInstanceInternalApplication.terminateByTriggerId(event.getTriggerId());
    }
}
