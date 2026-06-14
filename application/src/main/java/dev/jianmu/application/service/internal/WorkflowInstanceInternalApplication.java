package dev.jianmu.application.service.internal;

import dev.jianmu.application.command.WorkflowStartCmd;
import dev.jianmu.application.exception.DataNotFoundException;
import dev.jianmu.infrastructure.GlobalProperties;
import dev.jianmu.project.repository.ProjectLastExecutionRepository;
import dev.jianmu.project.repository.ProjectRepository;
import dev.jianmu.trigger.event.TriggerFailedEvent;
import dev.jianmu.workflow.aggregate.definition.Workflow;
import dev.jianmu.workflow.aggregate.process.ProcessStatus;
import dev.jianmu.workflow.aggregate.process.WorkflowInstance;
import dev.jianmu.workflow.repository.AsyncTaskInstanceRepository;
import dev.jianmu.workflow.repository.WorkflowInstanceRepository;
import dev.jianmu.workflow.repository.WorkflowRepository;
import dev.jianmu.workflow.service.WorkflowInstanceDomainService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 流程实例内部应用服务
 * <p>
 * 属于application模块service/internal包，负责流程实例的内部生命周期管理。
 * 核心功能包括：流程实例的创建/启动/结束/挂起/恢复/终止、
 * 流程状态检查、项目最后执行状态同步等。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
@Slf4j
public class WorkflowInstanceInternalApplication {
    /** 流程定义仓储 */
    private final WorkflowRepository workflowRepository;
    /** 流程实例仓储 */
    private final WorkflowInstanceRepository workflowInstanceRepository;
    /** 异步任务实例仓储 */
    private final AsyncTaskInstanceRepository asyncTaskInstanceRepository;
    /** 流程实例领域服务 */
    private final WorkflowInstanceDomainService workflowInstanceDomainService;
    /** Spring应用事件发布器 */
    private final ApplicationEventPublisher publisher;
    /** 项目仓储 */
    private final ProjectRepository projectRepository;
    /** 全局配置属性 */
    private final GlobalProperties globalProperties;
    /** 项目最近执行记录仓储 */
    private final ProjectLastExecutionRepository projectLastExecutionRepository;

    public WorkflowInstanceInternalApplication(
            WorkflowRepository workflowRepository,
            WorkflowInstanceRepository workflowInstanceRepository,
            AsyncTaskInstanceRepository asyncTaskInstanceRepository,
            WorkflowInstanceDomainService workflowInstanceDomainService,
            ApplicationEventPublisher publisher,
            ProjectRepository projectRepository,
            GlobalProperties globalProperties,
            ProjectLastExecutionRepository projectLastExecutionRepository
    ) {
        this.workflowRepository = workflowRepository;
        this.workflowInstanceRepository = workflowInstanceRepository;
        this.asyncTaskInstanceRepository = asyncTaskInstanceRepository;
        this.workflowInstanceDomainService = workflowInstanceDomainService;
        this.publisher = publisher;
        this.projectRepository = projectRepository;
        this.globalProperties = globalProperties;
        this.projectLastExecutionRepository = projectLastExecutionRepository;
    }

    // 创建流程
    /**
     * 创建流程实例
     *
     * @param cmd       流程启动命令
     * @param projectId 项目ID
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void create(WorkflowStartCmd cmd, String projectId) {
        Workflow workflow = this.workflowRepository
                .findByRefAndVersion(cmd.getWorkflowRef(), cmd.getWorkflowVersion())
                .orElseThrow(() -> new DataNotFoundException("未找到流程定义"));
        var project = this.projectRepository.findById(projectId)
                .orElseThrow(() -> new DataNotFoundException("未找到项目ID:" + projectId));
        var projectLastExecution = this.projectLastExecutionRepository.findByRef(project.getWorkflowRef())
                .orElseThrow(() -> new DataNotFoundException("未找到项目最后执行记录"));
        // 查询待运行的流程数
        int i = this.workflowInstanceRepository
                .findByRefAndStatuses(workflow.getRef(), List.of(ProcessStatus.INIT))
                .size();
        if (i >= this.globalProperties.getTriggerQueue().getMax()) {
            var triggerFailedEvent = TriggerFailedEvent.Builder.aTriggerFailedEvent()
                    .triggerId(cmd.getTriggerId())
                    .triggerType(cmd.getTriggerType())
                    .build();
            this.publisher.publishEvent(triggerFailedEvent);
            throw new RuntimeException("待执行流程数已超过最大值：" + this.globalProperties.getTriggerQueue().getMax());
        }
        // 查询serialNo
        AtomicInteger serialNo = new AtomicInteger(1);
        this.workflowInstanceRepository.findByRefAndSerialNoMax(workflow.getRef())
                .ifPresent(workflowInstance -> serialNo.set(workflowInstance.getSerialNo() + 1));
        // 创建新的流程实例
        WorkflowInstance workflowInstance = workflowInstanceDomainService.create(cmd.getTriggerId(), cmd.getTriggerType(), serialNo.get(), workflow);
        workflowInstance.init(cmd.getOccurredTime());
        projectLastExecution.init(workflowInstance.getId(), workflowInstance.getSerialNo(), cmd.getOccurredTime(), workflowInstance.getStatus().name());
        this.workflowInstanceRepository.add(workflowInstance);
        this.projectLastExecutionRepository.update(projectLastExecution);
    }

    // 启动流程
    /**
     * 启动流程实例
     *
     * @param workflowRef 流程引用
     * @param triggerId   触发器ID
     */
    @Transactional
    public void start(String workflowRef, String triggerId) {
        var project = this.projectRepository.findByWorkflowRef(workflowRef)
                .orElseThrow(() -> new DataNotFoundException("未找到项目, ref::" + workflowRef));
        var projectLastExecution = this.projectLastExecutionRepository.findByRef(project.getWorkflowRef())
                .orElseThrow(() -> new DataNotFoundException("未找到项目最后执行记录"));
        // 检查是否存在运行中的流程
        int i = this.workflowInstanceRepository
                .findByRefAndStatuses(workflowRef, List.of(ProcessStatus.RUNNING, ProcessStatus.SUSPENDED))
                .size();
        if (project.getConcurrent() < i) {
            MDC.put("triggerId", triggerId);
            log.warn("当前项目未开启并发执行。前序流程正在执行或已挂起，待执行完毕或手动终止后，当前流程将开始执行。");
            return;
        }
        this.workflowInstanceRepository.findByRefAndStatuses(workflowRef, List.of(ProcessStatus.INIT))
                .stream().limit(project.getConcurrent() - i)
                .forEach(workflowInstance -> {
                    workflowInstance.start();
                    if (!this.workflowInstanceRepository.running(workflowInstance)) {
                        return;
                    }
                    // 修改项目最后执行状态
                    projectLastExecution.running(workflowInstance.getId(), workflowInstance.getSerialNo(), workflowInstance.getStartTime(), workflowInstance.getStatus().name());
                    this.projectLastExecutionRepository.update(projectLastExecution);
                });
    }

    // 流程正常结束
    /**
     * 结束流程实例（正常完成）
     *
     * @param triggerId 触发器ID
     */
    @Transactional
    public void end(String triggerId) {
        var workflowInstance = this.workflowInstanceRepository.findByTriggerId(triggerId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例"));
        var projectLastExecution = this.projectLastExecutionRepository.findByRef(workflowInstance.getWorkflowRef())
                .orElseThrow(() -> new DataNotFoundException("未找到项目最后执行记录"));
        workflowInstance.end();
        projectLastExecution.end(workflowInstance.getId(), workflowInstance.getSerialNo(), workflowInstance.getStatus().name(), workflowInstance.getStartTime(), workflowInstance.getEndTime());
        this.workflowInstanceRepository.save(workflowInstance);
        this.projectLastExecutionRepository.update(projectLastExecution);
    }

    // 停止流程
    /**
     * 挂起流程实例
     *
     * @param instanceId 流程实例ID
     */
    @Transactional
    public void suspend(String instanceId) {
        var workflowInstance = this.workflowInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例"));
        var projectLastExecution = this.projectLastExecutionRepository.findByRef(workflowInstance.getWorkflowRef())
                .orElseThrow(() -> new DataNotFoundException("未找到项目最后执行记录"));
        // 终止流程
        MDC.put("triggerId", workflowInstance.getTriggerId());
        workflowInstance.suspend();
        projectLastExecution.suspend(workflowInstance.getId(), workflowInstance.getSerialNo(), workflowInstance.getStatus().name(), workflowInstance.getSuspendedTime());
        this.workflowInstanceRepository.save(workflowInstance);
        this.projectLastExecutionRepository.update(projectLastExecution);
    }

    /**
     * 恢复挂起的流程实例
     *
     * @param instanceId 流程实例ID
     * @param taskRef    恢复任务的引用
     */
    @Transactional
    public void resume(String instanceId, String taskRef) {
        var workflowInstance = this.workflowInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例"));
        if (workflowInstance.getStatus() != ProcessStatus.SUSPENDED) {
            return;
        }
        var projectLastExecution = this.projectLastExecutionRepository.findByRef(workflowInstance.getWorkflowRef())
                .orElseThrow(() -> new DataNotFoundException("未找到项目最后执行记录"));
        // 恢复流程
        MDC.put("triggerId", workflowInstance.getTriggerId());
        var asyncTaskInstances = this.asyncTaskInstanceRepository.findByInstanceId(instanceId);
        if (this.workflowInstanceDomainService.canResume(asyncTaskInstances, taskRef)) {
            workflowInstance.resume();
            projectLastExecution.resume(workflowInstance.getId(), workflowInstance.getSerialNo(), workflowInstance.getStartTime(), workflowInstance.getStatus().name());
            this.workflowInstanceRepository.save(workflowInstance);
            this.projectLastExecutionRepository.update(projectLastExecution);
        }
    }

    // 终止全部流程
    /**
     * 根据流程引用终止所有运行中的流程实例
     *
     * @param workflowRef 流程引用
     */
    @Async
    @Transactional
    public void terminateByRef(String workflowRef) {
        var projectLastExecution = this.projectLastExecutionRepository.findByRef(workflowRef)
                .orElseThrow(() -> new DataNotFoundException("未找到项目最后执行记录"));
        this.workflowInstanceRepository.findByRefAndStatuses(workflowRef, List.of(ProcessStatus.RUNNING, ProcessStatus.SUSPENDED))
                .forEach(workflowInstance -> {
                    MDC.put("triggerId", workflowInstance.getTriggerId());
                    workflowInstance.terminate();
                    projectLastExecution.end(workflowInstance.getId(), workflowInstance.getSerialNo(), workflowInstance.getStatus().name(), workflowInstance.getStartTime(), workflowInstance.getEndTime());
                    this.workflowInstanceRepository.save(workflowInstance);
                });
        this.projectLastExecutionRepository.update(projectLastExecution);
    }

    // 终止流程
    /**
     * 根据流程实例ID终止流程
     *
     * @param instanceId 流程实例ID
     */
    @Transactional
    public void terminate(String instanceId) {
        var workflowInstance = this.workflowInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例"));
        var projectLastExecution = this.projectLastExecutionRepository.findByRef(workflowInstance.getWorkflowRef())
                .orElseThrow(() -> new DataNotFoundException("未找到项目最后执行记录"));
        // 终止流程
        MDC.put("triggerId", workflowInstance.getTriggerId());
        workflowInstance.terminate();
        this.workflowInstanceRepository.save(workflowInstance);
        if (projectLastExecution.getStatus().equals(ProcessStatus.TERMINATED.name())) {
            log.warn("流程实例已终止，无需终止");
            return;
        }
        projectLastExecution.end(workflowInstance.getId(), workflowInstance.getSerialNo(), workflowInstance.getStatus().name(), workflowInstance.getStartTime(), workflowInstance.getEndTime());
        this.projectLastExecutionRepository.update(projectLastExecution);
    }

    // 终止流程
    /**
     * 根据触发器ID终止流程实例
     *
     * @param triggerId 触发器ID
     */
    @Async
    @Transactional
    public void terminateByTriggerId(String triggerId) {
        var workflowInstance = this.workflowInstanceRepository.findByTriggerId(triggerId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例"));
        var projectLastExecution = this.projectLastExecutionRepository.findByRef(workflowInstance.getWorkflowRef())
                .orElseThrow(() -> new DataNotFoundException("未找到项目最后执行记录"));
        // 终止流程
        MDC.put("triggerId", workflowInstance.getTriggerId());
        workflowInstance.terminate();
        projectLastExecution.end(workflowInstance.getId(), workflowInstance.getSerialNo(), workflowInstance.getStatus().name(), workflowInstance.getStartTime(), workflowInstance.getEndTime());
        this.workflowInstanceRepository.save(workflowInstance);
        this.projectLastExecutionRepository.update(projectLastExecution);
    }

    /**
     * 检查流程实例状态并提交领域事件
     *
     * @param triggerId 触发器ID
     */
    @Transactional
    public void statusCheck(String triggerId) {
        var workflowInstance = this.workflowInstanceRepository.findByTriggerId(triggerId)
                .orElseThrow(() -> new DataNotFoundException("未找到该流程实例"));
        workflowInstance.statusCheck();
        this.workflowInstanceRepository.commitEvents(workflowInstance);
    }
}
