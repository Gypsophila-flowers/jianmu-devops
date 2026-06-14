package dev.jianmu.application.service.internal;

import dev.jianmu.application.command.AsyncTaskActivatingCmd;
import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.infrastructure.exception.DBException;
import dev.jianmu.workflow.aggregate.process.TaskStatus;
import dev.jianmu.workflow.repository.AsyncTaskInstanceRepository;
import dev.jianmu.workflow.repository.WorkflowInstanceRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 异步任务实例内部应用服务
 * <p>
 * 属于application模块service/internal包，负责异步任务实例的内部状态管理。
 * 核心功能包括：异步任务激活/成功/终止/等待/运行/重试/忽略/停止等状态转换。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
@Slf4j
public class AsyncTaskInstanceInternalApplication {
    /** 异步任务实例仓储 */
    private final AsyncTaskInstanceRepository asyncTaskInstanceRepository;
    /** 流程实例仓储 */
    private final WorkflowInstanceRepository workflowInstanceRepository;

    public AsyncTaskInstanceInternalApplication(
            AsyncTaskInstanceRepository asyncTaskInstanceRepository,
            WorkflowInstanceRepository workflowInstanceRepository) {
        this.asyncTaskInstanceRepository = asyncTaskInstanceRepository;
        this.workflowInstanceRepository = workflowInstanceRepository;
    }

    /**
     * 激活异步任务实例
     *
     * @param cmd 异步任务激活命令
     */
    @Transactional
    public void activate(AsyncTaskActivatingCmd cmd) {
        var workflowInstance = this.workflowInstanceRepository.findByTriggerId(cmd.getTriggerId())
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例"));
        if (!workflowInstance.isRunning()) {
            log.warn("该流程实例已结束，无法创建新任务: {}", cmd.getAsyncTaskRef());
            return;
        }
        var asyncTaskInstance = this.asyncTaskInstanceRepository
                .findByTriggerIdAndTaskRef(cmd.getTriggerId(), cmd.getAsyncTaskRef())
                .orElseThrow(() -> new DataNotFoundException("未找到异步任务示例"));
        asyncTaskInstance.activating();
        try {
            this.asyncTaskInstanceRepository.activateById(asyncTaskInstance, cmd.getVersion());
        } catch (DBException.OptimisticLocking e) {
            log.warn("乐观锁异常，忽略");
        }
    }

    /**
     * 标记异步任务节点成功
     *
     * @param triggerId  触发器ID
     * @param nodeRef    节点引用
     * @param nextTarget 下一个目标节点
     * @param version    乐观锁版本号
     */
    @Transactional
    public void nodeSucceed(String triggerId, String nodeRef, String nextTarget, int version) {
        var asyncTaskInstance = this.asyncTaskInstanceRepository
                .findByTriggerIdAndTaskRef(triggerId, nodeRef)
                .orElseThrow(() -> new DataNotFoundException("未找到异步任务示例"));
        asyncTaskInstance.succeed(nextTarget);
        try {
            this.asyncTaskInstanceRepository.succeedById(asyncTaskInstance, version);
        } catch (DBException.OptimisticLocking e) {
            log.warn("乐观锁异常，忽略");
        }
    }

    /**
     * 根据触发器ID终止所有异步任务实例
     * <p>
     * 终止同一流程实例中所有运行中和等待中的任务，将挂起任务标记为失败
     * </p>
     *
     * @param triggerId 触发器ID
     */
    @Transactional
    public void terminateByTriggerId(String triggerId) {
        // 终止同一流程实例中所有运行中的任务
        var asyncTaskInstances = this.asyncTaskInstanceRepository.findByTriggerId(triggerId);
        asyncTaskInstances.stream()
                .filter(asyncTaskInstance -> !asyncTaskInstance.getAsyncTaskType().equalsIgnoreCase("end"))
                .filter(asyncTaskInstance -> asyncTaskInstance.getStatus() == TaskStatus.WAITING)
                .forEach(asyncTaskInstance -> {
                    asyncTaskInstance.terminate();
                    log.info("终止待执行任务: " + asyncTaskInstance.getAsyncTaskRef());
                    this.asyncTaskInstanceRepository.updateById(asyncTaskInstance);
                });
        asyncTaskInstances.stream()
                .filter(asyncTaskInstance -> !asyncTaskInstance.getAsyncTaskType().equalsIgnoreCase("end"))
                .filter(asyncTaskInstance -> asyncTaskInstance.getStatus() == TaskStatus.RUNNING)
                .forEach(asyncTaskInstance -> {
                    asyncTaskInstance.terminate();
                    log.info("终止运行中任务: " + asyncTaskInstance.getAsyncTaskRef());
                    this.asyncTaskInstanceRepository.updateById(asyncTaskInstance);
                });
        asyncTaskInstances.stream()
                .filter(asyncTaskInstance -> asyncTaskInstance.getStatus() == TaskStatus.SUSPENDED)
                .forEach(asyncTaskInstance -> {
                    asyncTaskInstance.fail();
                    log.info("终止挂起任务: " + asyncTaskInstance.getAsyncTaskRef());
                    this.asyncTaskInstanceRepository.updateById(asyncTaskInstance);
                });
    }

    /**
     * 将异步任务实例设置为等待状态
     *
     * @param asyncTaskInstanceId 异步任务实例ID
     */
    @Transactional
    public void waiting(String asyncTaskInstanceId) {
        this.asyncTaskInstanceRepository.findById(asyncTaskInstanceId)
                .ifPresent(asyncTaskInstance -> {
                    asyncTaskInstance.waiting();
                    this.asyncTaskInstanceRepository.updateById(asyncTaskInstance);
                });
    }

    /**
     * 将异步任务实例设置为运行状态
     *
     * @param asyncTaskInstanceId 异步任务实例ID
     */
    @Transactional
    public void run(String asyncTaskInstanceId) {
        this.asyncTaskInstanceRepository.findById(asyncTaskInstanceId)
                .ifPresent(asyncTaskInstance -> {
                    asyncTaskInstance.run();
                    this.asyncTaskInstanceRepository.updateById(asyncTaskInstance);
                });
    }

    /**
     * 重试异步任务实例
     *
     * @param instanceId 流程实例ID
     * @param taskRef    任务引用
     */
    @Transactional
    public void retry(String instanceId, String taskRef) {
        var workflowInstance = this.workflowInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例: " + instanceId));
        MDC.put("triggerId", workflowInstance.getTriggerId());
        var asyncTaskInstance = this.asyncTaskInstanceRepository.findByTriggerIdAndTaskRef(workflowInstance.getTriggerId(), taskRef)
                .orElseThrow(() -> new DataNotFoundException("未找到该节点实例: " + taskRef));
        var version = asyncTaskInstance.getVersion();
        asyncTaskInstance.retry();
        this.asyncTaskInstanceRepository.retryById(asyncTaskInstance, version);
    }

    /**
     * 忽略异步任务实例
     *
     * @param instanceId 流程实例ID
     * @param taskRef    任务引用
     */
    @Transactional
    public void ignore(String instanceId, String taskRef) {
        var workflowInstance = this.workflowInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例: " + instanceId));
        MDC.put("triggerId", workflowInstance.getTriggerId());
        var asyncTaskInstance = this.asyncTaskInstanceRepository.findByTriggerIdAndTaskRef(workflowInstance.getTriggerId(), taskRef)
                .orElseThrow(() -> new DataNotFoundException("未找到该节点实例: " + taskRef));
        asyncTaskInstance.doIgnore();
        this.asyncTaskInstanceRepository.ignoreById(asyncTaskInstance);
    }

    /**
     * 停止异步任务实例
     * <p>
     * 若流程已终止则标记任务为失败，否则将任务挂起
     * </p>
     *
     * @param triggerId           触发器ID
     * @param asyncTaskInstanceId 异步任务实例ID
     */
    @Transactional
    public void stop(String triggerId, String asyncTaskInstanceId) {
        var workflowInstance = this.workflowInstanceRepository.findByTriggerId(triggerId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例: " + triggerId));
        MDC.put("triggerId", workflowInstance.getTriggerId());
        if (!workflowInstance.isRunning()) {
            log.info("流程已终止，任务无需挂起");
            this.asyncTaskInstanceRepository.findById(asyncTaskInstanceId)
                    .ifPresent(asyncTaskInstance -> {
                        asyncTaskInstance.fail();
                        this.asyncTaskInstanceRepository.updateById(asyncTaskInstance);
                    });
            return;
        }
        this.asyncTaskInstanceRepository.findById(asyncTaskInstanceId)
                .ifPresent(asyncTaskInstance -> {
                    asyncTaskInstance.stop();
                    this.asyncTaskInstanceRepository.updateById(asyncTaskInstance);
                });
    }

    /**
     * 标记异步任务实例为成功状态
     *
     * @param asyncTaskInstanceId 异步任务实例ID
     */
    @Transactional
    public void succeed(String asyncTaskInstanceId) {
        this.asyncTaskInstanceRepository.findById(asyncTaskInstanceId)
                .ifPresent(asyncTaskInstance -> {
                    asyncTaskInstance.succeed();
                    this.asyncTaskInstanceRepository.updateById(asyncTaskInstance);
                });
    }
}
