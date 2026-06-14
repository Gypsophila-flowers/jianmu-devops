package dev.jianmu.workflow.service;

import dev.jianmu.workflow.aggregate.definition.Workflow;
import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import dev.jianmu.workflow.aggregate.process.TaskStatus;
import dev.jianmu.workflow.aggregate.process.WorkflowInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 流程实例领域服务，属于 workflow-core 模块服务层。
 * <p>
 * 提供流程运行实例的创建和恢复判断等业务逻辑。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class WorkflowInstanceDomainService {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(WorkflowInstanceDomainService.class);

    /**
     * 创建流程运行实例。
     * <p>
     * 根据触发器信息和流程定义构造新的流程运行实例。
     * </p>
     *
     * @param triggerId   触发器ID
     * @param triggerType 触发器类型
     * @param serialNo    执行顺序号
     * @param workflow    流程定义
     * @return 新创建的流程运行实例
     */
    public WorkflowInstance create(String triggerId, String triggerType, int serialNo, Workflow workflow) {
        return WorkflowInstance.Builder.aWorkflowInstance()
                .serialNo(serialNo)
                .triggerId(triggerId)
                .triggerType(triggerType)
                .name(workflow.getName())
                .description(workflow.getDescription())
                .workflowRef(workflow.getRef())
                .workflowVersion(workflow.getVersion())
                .build();
    }

    /**
     * 判断流程实例是否可以恢复运行。
     * <p>
     * 除了当前挂起任务之外，若还有其他非挂起且非失败的任务，则可以恢复。
     * </p>
     *
     * @param asyncTaskInstances 异步任务实例列表
     * @param taskRef            当前任务引用名称
     * @return 若可以恢复返回true，否则返回false
     */
    public boolean canResume(List<AsyncTaskInstance> asyncTaskInstances, String taskRef) {
        var c = asyncTaskInstances.stream()
                .filter(t -> !t.getAsyncTaskRef().equals(taskRef))
                .filter(t -> t.getStatus() != TaskStatus.SUSPENDED)
                .filter(t -> t.getStatus() != TaskStatus.FAILED)
                .count();
        return c != 0;
    }
}
