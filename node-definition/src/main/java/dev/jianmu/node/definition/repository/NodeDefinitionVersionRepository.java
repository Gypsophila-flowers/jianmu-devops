package dev.jianmu.node.definition.repository;

import dev.jianmu.node.definition.aggregate.NodeDefinitionVersion;

import java.util.List;
import java.util.Optional;

/**
 * 节点定义版本仓储接口
 * <p>
 * 属于 node-definition 模块，提供节点定义版本聚合的持久化操作。
 * 支持按所属者引用、节点引用和版本号查询，按所属者引用和节点引用查询版本列表，
 * 新增或更新版本，以及按所属者引用和节点引用删除版本。
 * </p>
 *
 * @author Ethan Liu
 */
public interface NodeDefinitionVersionRepository {
    /**
     * 根据所属者引用、节点引用和版本号查找节点定义版本
     *
     * @param ownerRef 所属者唯一引用
     * @param ref      节点定义唯一引用名称
     * @param version  版本号
     * @return 包含节点定义版本的 Optional 对象，若不存在则返回空的 Optional
     */
    Optional<NodeDefinitionVersion> findByOwnerRefAndRefAndVersion(String ownerRef, String ref, String version);

    /**
     * 根据所属者引用和节点引用查找所有版本列表
     *
     * @param ownerRef 所属者唯一引用
     * @param ref      节点定义唯一引用名称
     * @return 该节点定义的所有版本列表
     */
    List<NodeDefinitionVersion> findByOwnerRefAndRef(String ownerRef, String ref);

    /**
     * 保存或更新节点定义版本
     * <p>
     * 若版本已存在则更新，否则新增保存。
     * </p>
     *
     * @param nodeDefinitionVersion 待保存或更新的节点定义版本
     */
    void saveOrUpdate(NodeDefinitionVersion nodeDefinitionVersion);

    /**
     * 根据所属者引用和节点引用删除所有版本
     *
     * @param ownerRef 所属者唯一引用
     * @param ref      节点定义唯一引用名称
     */
    void deleteByOwnerRefAndRef(String ownerRef, String ref);
}
