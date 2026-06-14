package dev.jianmu.infrastructure.mybatis.trigger;

import dev.jianmu.infrastructure.mapper.trigger.TriggerEventMapper;
import dev.jianmu.infrastructure.mapper.trigger.TriggerEventParameterMapper;
import dev.jianmu.trigger.event.TriggerEvent;
import dev.jianmu.trigger.repository.TriggerEventRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 触发器事件仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.trigger 子包，基于 MyBatis 实现 {@link TriggerEventRepository}。
 * 提供触发器事件及其参数的增删查功能，支持批量删除和参数关联查询。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class TriggerEventRepositoryImpl implements TriggerEventRepository {
    private final TriggerEventMapper triggerEventMapper;
    private final TriggerEventParameterMapper triggerEventParameterMapper;

    public TriggerEventRepositoryImpl(
        TriggerEventMapper triggerEventMapper,
        TriggerEventParameterMapper triggerEventParameterMapper
    ) {
        this.triggerEventMapper = triggerEventMapper;
        this.triggerEventParameterMapper = triggerEventParameterMapper;
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<TriggerEvent> findById(String id) {
        return this.triggerEventMapper.findById(id).map(triggerEvent -> {
            var parameters = this.triggerEventParameterMapper.findById(triggerEvent.getId());
            triggerEvent.setParameters(parameters);
            return triggerEvent;
        });
    }

    /**
     * 新增项目
     * @param triggerEvent
     * @return 查询结果
     */

    @Override
    public void save(TriggerEvent triggerEvent) {
        this.triggerEventMapper.save(triggerEvent);
        triggerEvent.getParameters().forEach(parameter -> {
            this.triggerEventParameterMapper.save(triggerEvent.getId(), parameter);
        });
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public void deleteByTriggerId(String triggerId) {
        this.triggerEventMapper.deleteByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public void deleteParameterByTriggerId(String triggerId) {
        this.triggerEventParameterMapper.deleteByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @param projectId
     * @return 查询结果
     */

    @Override
    public void deleteByProjectId(String projectId) {
        this.triggerEventMapper.deleteByProjectId(projectId);
    }

    /**
     * 新增项目
     * @param triggerIds
     * @return 查询结果
     */

    @Override
    public void deleteParameterByTriggerIdIn(List<String> triggerIds) {
        if (triggerIds.isEmpty()) {
            return;
        }
        this.triggerEventParameterMapper.deleteParameterByTriggerIdIn(triggerIds);
    }

    /**
     * 新增项目
     * @param triggerIds
     * @return 查询结果
     */

    @Override
    public List<String> findParameterIdByTriggerIdIn(List<String> triggerIds) {
        if (triggerIds.isEmpty()) {
            return List.of();
        }
        return this.triggerEventParameterMapper.findParameterIdByTriggerIdIn(triggerIds);
    }
}
