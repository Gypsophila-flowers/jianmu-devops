package dev.jianmu.workflow.repository;

import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;

import java.util.List;
import java.util.Optional;

/**
 * 异步任务实例仓储接口，属于 workflow-core 模块仓储层。
 * <p>
 * 提供异步任务实例聚合根的持久化操作，包括查找、保存和删除。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface AsyncTaskInstanceRepository {
    /**
     * 根据ID查找异步任务实例。
     *
     * @param id 异步任务实例ID
     * @return 异步任务实例可选对象
     */
    Optional<AsyncTaskInstance> findById(String id);

    List<AsyncTaskInstance> findByInstanceId(String instanceId);

    /**
     * 根据触发器ID查找异步任务实例列表。
     *
     * @param triggerId 触发器ID
     * @return 异步任务实例列表
     */
    List<AsyncTaskInstance> findByTriggerId(String triggerId);

    /**
     * 根据触发器ID和任务引用名称查找异步任务实例列表。
     *
     * @param triggerId   触发器ID
     * @param taskRef     任务定义引用名称
     * @return 异步任务实例列表
     */
    Optional<AsyncTaskInstance> findByTriggerIdAndTaskRef(String triggerId, String taskRef);

    void addAll(List<AsyncTaskInstance> asyncTaskInstances);

    void updateById(AsyncTaskInstance asyncTaskInstance);

    void succeedById(AsyncTaskInstance asyncTaskInstance, int version);

    void activateById(AsyncTaskInstance asyncTaskInstance, int version);

    void retryById(AsyncTaskInstance asyncTaskInstance, int version);

    void ignoreById(AsyncTaskInstance asyncTaskInstance);

    void updateAll(List<AsyncTaskInstance> asyncTaskInstances);

    void deleteByWorkflowInstanceId(String workflowInstanceId);

    void deleteByWorkflowRef(String workflowRef);
}
