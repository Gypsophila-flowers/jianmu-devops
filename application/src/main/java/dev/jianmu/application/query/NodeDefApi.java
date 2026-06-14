package dev.jianmu.application.query;

import dev.jianmu.node.definition.aggregate.ShellNode;

import java.util.List;
import java.util.Set;

/**
 * 节点定义查询API
 * <p>
 * 属于application模块query包，定义节点定义的查询接口。
 * 提供根据类型集合、单个类型查询节点定义以及添加Shell节点的能力。
 * </p>
 *
 * @author Ethan Liu
 */
public interface NodeDefApi {
    /**
     * 根据类型集合查询节点定义列表
     *
     * @param types 节点类型集合
     * @return 节点定义列表
     */
    List<NodeDef> findByTypes(Set<String> types);

    /**
     * 根据类型集合获取节点定义列表
     *
     * @param types 节点类型集合
     * @return 节点定义列表
     */
    List<NodeDef> getByTypes(Set<String> types);

    /**
     * 根据单个类型查询节点定义
     *
     * @param type 节点类型
     * @return 节点定义
     */
    NodeDef findByType(String type);

    /**
     * 根据单个类型获取节点定义
     *
     * @param type 节点类型
     * @return 节点定义
     */
    NodeDef getByType(String type);

    /**
     * 添加Shell节点列表
     *
     * @param shellNodes Shell节点列表
     */
    void addShellNodes(List<ShellNode> shellNodes);
}
