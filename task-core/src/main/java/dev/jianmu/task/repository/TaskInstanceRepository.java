package dev.jianmu.task.repository;

import dev.jianmu.task.aggregate.InstanceStatus;
import dev.jianmu.task.aggregate.TaskInstance;

import java.util.List;
import java.util.Optional;

/**
 * 任务实例仓储接口，属于 task-core 模块。
 * <p>
 * 定义任务实例的持久化操作契约，包括任务实例的增删改查、状态更新、
 * Worker分配、事件提交等操作。基础设施层需提供具体实现，
 * 负责与数据库或其他持久化存储进行交互。
 * </p>
 *
 * @author Ethan Liu
 */
public interface TaskInstanceRepository {
    /**
     * 添加新的任务实例
     *
     * @param taskInstance 待添加的任务实例
     */
    void add(TaskInstance taskInstance);

    /**
     * 更新任务实例状态
     *
     * @param taskInstance 包含更新状态的任务实例
     */
    void updateStatus(TaskInstance taskInstance);

    /**
     * 更新任务实例的Worker ID
     *
     * @param taskInstance 包含更新Worker ID的任务实例
     */
    void updateWorkerId(TaskInstance taskInstance);

    /**
     * 接受任务，使用乐观锁机制确保任务不会被重复接受
     *
     * @param taskInstance 待接受的任务实例
     * @return 如果接受成功返回true，否则返回false
     */
    boolean acceptTask(TaskInstance taskInstance);

    /**
     * 终止任务实例
     *
     * @param taskInstance 待终止的任务实例
     */
    void terminate(TaskInstance taskInstance);

    /**
     * 保存执行成功的任务实例
     *
     * @param taskInstance 执行成功的任务实例
     */
    void saveSucceeded(TaskInstance taskInstance);

    /**
     * 提交任务实例的领域事件
     *
     * @param taskInstance 包含待提交事件的任务实例
     */
    void commitEvent(TaskInstance taskInstance);

    /**
     * 根据实例ID查找任务实例
     *
     * @param instanceId 任务实例ID
     * @return 查找到的任务实例，若不存在返回空的Optional
     */
    Optional<TaskInstance> findById(String instanceId);

    /**
     * 根据业务ID查找最大执行顺序号的任务实例
     *
     * @param businessId 外部业务ID
     * @return 查找到的任务实例，若不存在返回空的Optional
     */
    Optional<TaskInstance> findByBusinessIdAndMaxSerialNo(String businessId);

    /**
     * 根据触发ID查找所有关联的任务实例
     *
     * @param triggerId 外部触发ID
     * @return 关联的任务实例列表
     */
    List<TaskInstance> findByTriggerId(String triggerId);

    /**
     * 根据Worker ID查找所有分配给该Worker的任务实例
     *
     * @param workerId Worker ID
     * @return 分配给该Worker的任务实例列表
     */
    List<TaskInstance> findByWorkerId(String workerId);

    /**
     * 查找所有正在运行中的任务实例
     *
     * @return 正在运行中的任务实例列表
     */
    List<TaskInstance> findRunningTask();

    /**
     * 根据业务ID查找所有关联的任务实例
     *
     * @param businessId 外部业务ID
     * @return 关联的任务实例列表
     */
    List<TaskInstance> findByBusinessId(String businessId);

    /**
     * 分页查询所有任务实例
     *
     * @param pageNum  页码（从1开始）
     * @param pageSize 每页大小
     * @return 当前页的任务实例列表
     */
    List<TaskInstance> findAll(int pageNum, int pageSize);

    /**
     * 根据流程定义引用删除所有关联的任务实例
     *
     * @param workflowRef 流程定义引用
     */
    void deleteByWorkflowRef(String workflowRef);

    /**
     * 根据触发ID删除所有关联的任务实例
     *
     * @param triggerId 外部触发ID
     */
    void deleteByTriggerId(String triggerId);

    /**
     * 根据Worker ID删除所有关联的任务实例
     *
     * @param workerId Worker ID
     */
    void deleteByWorkerId(String workerId);

    /**
     * 根据Worker ID和触发ID查找任务实例（限制返回一条）
     *
     * @param workerId  Worker ID
     * @param triggerId 外部触发ID
     * @return 查找到的任务实例，若不存在返回空的Optional
     */
    Optional<TaskInstance> findByWorkerIdAndTriggerIdLimit(String workerId, String triggerId);

    /**
     * 根据业务ID和版本号查找任务实例
     *
     * @param businessId 外部业务ID
     * @param version    任务版本号
     * @return 查找到的任务实例，若不存在返回空的Optional
     */
    Optional<TaskInstance> findByBusinessIdAndVersion(String businessId, int version);

    /**
     * 根据触发ID和任务状态查找任务实例
     *
     * @param triggerId 外部触发ID
     * @param status    任务实例状态
     * @return 符合条件的任务实例列表
     */
    List<TaskInstance> findByTriggerIdAndStatus(String triggerId, InstanceStatus status);

    /**
     * 根据流程定义引用查找任务实例的ID和引用信息
     *
     * @param workflowRef 流程定义引用
     * @return 包含ID和引用信息的任务实例列表
     */
    List<TaskInstance> findIdAndRefByWorkflowRef(String workflowRef);
}
