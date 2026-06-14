package dev.jianmu.workflow.repository;

import dev.jianmu.workflow.aggregate.process.ProcessStatus;
import dev.jianmu.workflow.aggregate.process.WorkflowInstance;

import java.util.List;
import java.util.Optional;

/**
 * 流程运行实例仓储接口，属于 workflow-core 模块仓储层。
 * <p>
 * 提供流程运行实例聚合根的持久化操作，包括查找、保存和删除。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */

public interface WorkflowInstanceRepository {

    List<WorkflowInstance> findByRefAndStatuses(String workflowRef, List<ProcessStatus> statuses);

    Optional<WorkflowInstance> findByRefAndStatusAndSerialNoMin(String workflowRef, ProcessStatus status);

    List<WorkflowInstance> findByWorkflowRefLimit(String workflowRef, long offset);

    Optional<WorkflowInstance> findById(String instanceId);

    Optional<WorkflowInstance> findByTriggerId(String triggerId);

    void add(WorkflowInstance workflowInstance);

    void save(WorkflowInstance workflowInstance);

    boolean running(WorkflowInstance workflowInstance);

    void commitEvents(WorkflowInstance workflowInstance);

    List<WorkflowInstance> findAll(int pageNum, int pageSize);

    List<WorkflowInstance> findByRef(String workflowRef);

    Optional<WorkflowInstance> findByRefAndSerialNoMax(String workflowRef);

    List<WorkflowInstance> findByRefOffset(String workflowRef, long offset);

    void deleteByWorkflowRef(String workflowRef);

    void deleteById(String id);

    List<WorkflowInstance> findByWorkflowAndRunningStatusOffset(String workflowRef, Long offset);
}
