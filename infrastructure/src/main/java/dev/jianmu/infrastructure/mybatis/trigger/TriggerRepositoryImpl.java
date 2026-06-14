package dev.jianmu.infrastructure.mybatis.trigger;

import dev.jianmu.infrastructure.mapper.trigger.TriggerMapper;
import dev.jianmu.trigger.aggregate.Trigger;
import dev.jianmu.trigger.repository.TriggerRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 触发器仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.trigger 子包，基于 MyBatis 实现 {@link TriggerRepository}。
 * 提供触发器的增删改查功能，支持按项目ID和类型查询。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class TriggerRepositoryImpl implements TriggerRepository {
    private final TriggerMapper triggerMapper;

    public TriggerRepositoryImpl(TriggerMapper triggerMapper) {
        this.triggerMapper = triggerMapper;
    }

    /**
     * 新增项目
     * @param trigger
     * @return 查询结果
     */

    @Override
    public void add(Trigger trigger) {
        this.triggerMapper.add(trigger);
    }

    /**
     * 新增项目
     * @param trigger
     * @return 查询结果
     */

    @Override
    public void updateById(Trigger trigger) {
        this.triggerMapper.updateById(trigger);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public void deleteById(String id) {
        this.triggerMapper.deleteById(id);
    }

    /**
     * 新增项目
     * @param projectId
     * @return 查询结果
     */

    @Override
    public Optional<Trigger> findByProjectId(String projectId) {
        return this.triggerMapper.findByProjectId(projectId);
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public Optional<Trigger> findByTriggerId(String triggerId) {
        return this.triggerMapper.findByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @return 查询结果
     */

    @Override
    public List<Trigger> findCronTriggerAll() {
        return this.triggerMapper.findAllByType(Trigger.Type.CRON);
    }
}
