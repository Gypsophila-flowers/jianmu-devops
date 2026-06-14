package dev.jianmu.workflow.repository;

import dev.jianmu.workflow.aggregate.parameter.Parameter;

import java.util.List;
import java.util.Set;

/**
 * 参数仓储接口，属于 workflow-core 模块仓储层。
 * <p>
 * 提供参数聚合根的持久化操作，包括批量查找和批量保存。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface ParameterRepository {
    void addAll(List<Parameter> parameters);

    /**
     * 根据参数ID集合批量查找参数。
     *
     * @param ids 参数ID集合
     * @return 参数列表
     */
    List<Parameter> findByIds(Set<String> ids);

    void deleteByIdIn(List<String> ids);
}
