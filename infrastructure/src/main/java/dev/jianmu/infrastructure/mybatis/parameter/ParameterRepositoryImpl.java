package dev.jianmu.infrastructure.mybatis.parameter;

import dev.jianmu.infrastructure.mapper.parameter.ParameterMapper;
import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.repository.ParameterRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * 参数仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.parameter 子包，基于 MyBatis 实现 {@link ParameterRepository}。
 * 提供参数的批量新增、按ID批量查询和批量删除功能。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class ParameterRepositoryImpl implements ParameterRepository {
    private final ParameterMapper parameterMapper;

    public ParameterRepositoryImpl(ParameterMapper parameterMapper) {
        this.parameterMapper = parameterMapper;
    }

    /**
     * 新增项目
     * @param parameters
     * @return 查询结果
     */

    @Override
    public void addAll(List<Parameter> parameters) {
        if (!parameters.isEmpty()) {
            this.parameterMapper.addAll(parameters);
        }
    }

    /**
     * 新增项目
     * @param ids
     * @return 查询结果
     */

    @Override
    public List<Parameter> findByIds(Set<String> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return this.parameterMapper.findByIds(ids);
    }

    /**
     * 新增项目
     * @param ids
     * @return 查询结果
     */

    @Override
    public void deleteByIdIn(List<String> ids) {
        if (ids.isEmpty()) {
            return;
        }
        this.parameterMapper.deleteByIdIn(ids);
    }
}
