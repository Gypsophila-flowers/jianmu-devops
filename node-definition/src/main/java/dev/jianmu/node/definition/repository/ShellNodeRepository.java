package dev.jianmu.node.definition.repository;

import dev.jianmu.node.definition.aggregate.ShellNode;

import java.util.List;
import java.util.Optional;

/**
 * Shell节点仓储接口
 * <p>
 * 属于 node-definition 模块，提供 Shell 节点定义的持久化操作。
 * 支持批量新增 Shell 节点以及按ID查询。
 * </p>
 *
 * @author Ethan Liu
 */
public interface ShellNodeRepository {
    /**
     * 批量新增Shell节点
     *
     * @param shellNodes 待新增的Shell节点列表
     */
    void addAll(List<ShellNode> shellNodes);

    /**
     * 根据ID查找Shell节点
     *
     * @param id Shell节点唯一标识
     * @return 包含Shell节点的 Optional 对象，若不存在则返回空的 Optional
     */
    Optional<ShellNode> findById(String id);
}
