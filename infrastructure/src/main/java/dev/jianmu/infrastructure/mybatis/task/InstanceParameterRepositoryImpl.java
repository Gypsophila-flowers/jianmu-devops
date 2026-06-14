package dev.jianmu.infrastructure.mybatis.task;

import dev.jianmu.infrastructure.mapper.task.InstanceParameterMapper;
import dev.jianmu.task.aggregate.InstanceParameter;
import dev.jianmu.task.repository.InstanceParameterRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * 任务实例参数仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.task 子包，基于 MyBatis 实现 {@link InstanceParameterRepository}。
 * 提供任务实例参数的批量新增、查询和删除功能。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class InstanceParameterRepositoryImpl implements InstanceParameterRepository {
    private final InstanceParameterMapper instanceParameterMapper;

    public InstanceParameterRepositoryImpl(InstanceParameterMapper instanceParameterMapper) {
        this.instanceParameterMapper = instanceParameterMapper;
    }

    /**
     * 新增项目
     * @param instanceParameters
     * @return 查询结果
     */

    @Override
    public void addAll(Set<InstanceParameter> instanceParameters) {
        if (!instanceParameters.isEmpty()) {
            this.instanceParameterMapper.addAll(instanceParameters);
        }
    }

    /**
     * 新增项目
     * @param instanceId
     * @return 查询结果
     */

    @Override
    public List<InstanceParameter> findByInstanceId(String instanceId) {
        return this.instanceParameterMapper.findByInstanceId(instanceId);
    }

    /**
     * 新增项目
     * @param instanceId
     * @param type
     * @return 查询结果
     */

    @Override
    public List<InstanceParameter> findByInstanceIdAndType(String instanceId, InstanceParameter.Type type) {
        return this.instanceParameterMapper.findByInstanceIdAndType(instanceId, type);
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public List<InstanceParameter> findLastOutputParamByTriggerId(String triggerId) {
        return this.instanceParameterMapper.findLastOutputParamByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @param triggerId
     * @return 查询结果
     */

    @Override
    public void deleteByTriggerId(String triggerId) {
        this.instanceParameterMapper.deleteByTriggerId(triggerId);
    }

    /**
     * 新增项目
     * @param triggerIds
     * @return 查询结果
     */

    @Override
    public void deleteByTriggerIdIn(List<String> triggerIds) {
        if (triggerIds.isEmpty()) {
            return;
        }
        this.instanceParameterMapper.deleteByTriggerIdIn(triggerIds);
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
        return this.instanceParameterMapper.findParameterIdByTriggerIdIn(triggerIds);
    }
}
