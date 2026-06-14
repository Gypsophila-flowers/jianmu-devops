package dev.jianmu.api.query;

import dev.jianmu.application.query.NodeDef;
import dev.jianmu.application.query.NodeDefApi;
import dev.jianmu.application.service.HubApplication;
import dev.jianmu.node.definition.aggregate.ShellNode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * 节点定义查询API实现类
 * <p>
 * 属于api模块query包，实现应用层NodeDefApi接口，
 * 委托HubApplication完成节点定义的查询和Shell节点的添加操作。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
public class NodeDefApiImpl implements NodeDefApi {
    /** 节点库应用服务 */
    private final HubApplication hubApplication;

    public NodeDefApiImpl(HubApplication hubApplication) {
        this.hubApplication = hubApplication;
    }

    /**
     * 根据类型集合查找节点定义列表
     *
     * @param types 节点定义类型集合
     * @return 节点定义列表
     */
    @Override
    public List<NodeDef> findByTypes(Set<String> types) {
        return this.hubApplication.findByTypes(types);
    }

    /**
     * 根据类型集合获取节点定义列表（包含本地节点）
     *
     * @param types 节点定义类型集合
     * @return 节点定义列表
     */
    @Override
    public List<NodeDef> getByTypes(Set<String> types) {
        return this.hubApplication.getByTypes(types);
    }

    /**
     * 根据类型查找节点定义
     *
     * @param type 节点定义类型
     * @return 节点定义
     */
    @Override
    public NodeDef findByType(String type) {
        return this.hubApplication.findByType(type);
    }

    /**
     * 根据类型获取节点定义（包含本地节点）
     *
     * @param type 节点定义类型
     * @return 节点定义
     */
    @Override
    public NodeDef getByType(String type) {
        return this.hubApplication.getByType(type);
    }

    /**
     * 添加Shell节点定义列表
     *
     * @param shellNodes Shell节点列表
     */
    @Override
    public void addShellNodes(List<ShellNode> shellNodes) {
        this.hubApplication.addShellNodes(shellNodes);
    }
}
