package dev.jianmu.task.repository;

import dev.jianmu.task.aggregate.InstanceParameter;

import java.util.List;
import java.util.Set;

/**
 * 任务实例参数仓储接口，属于 task-core 模块。
 * <p>
 * 定义任务实例参数的持久化操作契约，包括参数的批量添加、按实例ID和类型查询、
 * 按触发ID查询输出参数、按触发ID删除参数以及参数ID查询等操作。
 * 基础设施层需提供具体实现，负责与数据库或其他持久化存储进行交互。
 * </p>
 *
 * @author Ethan Liu
 */
public interface InstanceParameterRepository {
    /**
     * 批量添加任务实例参数
     *
     * @param instanceParameters 待添加的参数集合
     */
    void addAll(Set<InstanceParameter> instanceParameters);

    /**
     * 根据任务实例ID查找所有关联的参数
     *
     * @param instanceId 任务实例ID
     * @return 关联的参数列表
     */
    List<InstanceParameter> findByInstanceId(String instanceId);

    /**
     * 根据任务实例ID和参数类型查找参数
     *
     * @param instanceId 任务实例ID
     * @param type       参数类型（INPUT 或 OUTPUT）
     * @return 符合条件的参数列表
     */
    List<InstanceParameter> findByInstanceIdAndType(String instanceId, InstanceParameter.Type type);

    /**
     * 根据触发ID查找最近一次的输出参数
     *
     * @param triggerId 外部触发ID
     * @return 最近一次的输出参数列表
     */
    List<InstanceParameter> findLastOutputParamByTriggerId(String triggerId);

    /**
     * 根据触发ID删除所有关联的参数
     *
     * @param triggerId 外部触发ID
     */
    void deleteByTriggerId(String triggerId);

    /**
     * 根据多个触发ID批量删除关联的参数
     *
     * @param triggerIds 触发ID列表
     */
    void deleteByTriggerIdIn(List<String> triggerIds);

    /**
     * 根据多个触发ID查找关联的参数ID
     *
     * @param triggerIds 触发ID列表
     * @return 关联的参数ID列表
     */
    List<String> findParameterIdByTriggerIdIn(List<String> triggerIds);
}
