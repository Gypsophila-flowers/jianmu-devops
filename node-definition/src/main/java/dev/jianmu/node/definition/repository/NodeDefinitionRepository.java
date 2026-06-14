package dev.jianmu.node.definition.repository;

import dev.jianmu.node.definition.aggregate.NodeDefinition;

import java.util.Optional;

/**
 * 节点定义仓储接口
 * <p>
 * 属于 node-definition 模块，提供节点定义聚合根的持久化操作。
 * 支持按ID查询、新增或更新、以及按ID删除节点定义。
 * </p>
 *
 * @author Ethan Liu
 */
public interface NodeDefinitionRepository {
    /**
     * 根据ID查找节点定义
     *
     * @param id 节点定义唯一标识
     * @return 包含节点定义的 Optional 对象，若不存在则返回空的 Optional
     */
    Optional<NodeDefinition> findById(String id);

    /**
     * 保存或更新节点定义
     * <p>
     * 若节点定义已存在则更新，否则新增保存。
     * </p>
     *
     * @param nodeDefinition 待保存或更新的节点定义
     */
    void saveOrUpdate(NodeDefinition nodeDefinition);

    /**
     * 根据ID删除节点定义
     *
     * @param id 待删除的节点定义唯一标识
     */
    void deleteById(String id);
}
