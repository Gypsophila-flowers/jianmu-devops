package dev.jianmu.trigger.repository;

import dev.jianmu.trigger.event.TriggerEvent;

import java.util.List;
import java.util.Optional;

/**
 * 触发器事件仓储接口
 * <p>
 * 属于 trigger-core 模块，是触发器事件实体的持久化仓储接口。
 * 提供触发器事件及其参数的存储、查询和删除操作，是领域层与基础设施层之间的契约。
 * 具体实现由基础设施层提供。
 * </p>
 *
 * @author Ethan Liu
 */
public interface TriggerEventRepository {
    /**
     * 根据ID查找触发器事件
     *
     * @param id 触发器事件ID
     * @return 对应的触发器事件，如果不存在则返回空的 Optional
     */
    Optional<TriggerEvent> findById(String id);

    /**
     * 保存触发器事件
     *
     * @param triggerEvent 待保存的触发器事件实体
     */
    void save(TriggerEvent triggerEvent);

    /**
     * 根据触发器ID删除触发器事件
     *
     * @param triggerId 触发器ID
     */
    void deleteByTriggerId(String triggerId);

    /**
     * 根据触发器ID删除关联的事件参数
     *
     * @param triggerId 触发器ID
     */
    void deleteParameterByTriggerId(String triggerId);

    /**
     * 根据项目ID删除触发器事件
     *
     * @param projectId 项目ID
     */
    void deleteByProjectId(String projectId);

    /**
     * 根据多个触发器ID批量删除关联的事件参数
     *
     * @param triggerIds 触发器ID列表
     */
    void deleteParameterByTriggerIdIn(List<String> triggerIds);

    /**
     * 根据多个触发器ID批量查询关联的参数ID
     *
     * @param triggerIds 触发器ID列表
     * @return 关联的参数ID列表
     */
    List<String> findParameterIdByTriggerIdIn(List<String> triggerIds);
}
