package dev.jianmu.trigger.repository;

import dev.jianmu.trigger.aggregate.Trigger;

import java.util.List;
import java.util.Optional;

/**
 * 触发器仓储接口
 * <p>
 * 属于 trigger-core 模块，是触发器聚合根的持久化仓储接口。
 * 提供触发器聚合的增删查操作，是领域层与基础设施层之间的契约。
 * 具体实现由基础设施层提供。
 * </p>
 *
 * @author Ethan Liu
 */
public interface TriggerRepository {
    /**
     * 添加触发器
     *
     * @param trigger 待添加的触发器实体
     */
    void add(Trigger trigger);

    /**
     * 根据ID更新触发器
     *
     * @param trigger 包含更新信息的触发器实体
     */
    void updateById(Trigger trigger);

    /**
     * 根据ID删除触发器
     *
     * @param id 待删除的触发器ID
     */
    void deleteById(String id);

    /**
     * 根据项目ID查找触发器
     *
     * @param projectId 项目ID
     * @return 关联的触发器，如果不存在则返回空的 Optional
     */
    Optional<Trigger> findByProjectId(String projectId);

    /**
     * 根据触发器ID查找触发器
     *
     * @param triggerId 触发器ID
     * @return 对应的触发器，如果不存在则返回空的 Optional
     */
    Optional<Trigger> findByTriggerId(String triggerId);

    /**
     * 查询所有定时调度类型的触发器
     *
     * @return 所有 CRON 类型的触发器列表
     */
    List<Trigger> findCronTriggerAll();
}
