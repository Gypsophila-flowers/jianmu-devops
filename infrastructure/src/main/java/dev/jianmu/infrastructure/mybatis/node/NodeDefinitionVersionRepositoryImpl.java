package dev.jianmu.infrastructure.mybatis.node;

import dev.jianmu.infrastructure.mapper.node.NodeDefinitionVersionMapper;
import dev.jianmu.node.definition.aggregate.NodeDefinitionVersion;
import dev.jianmu.node.definition.repository.NodeDefinitionVersionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 节点定义版本仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.node 子包，基于 MyBatis 实现 {@link NodeDefinitionVersionRepository}。
 * 提供节点定义版本的查询、保存和删除功能。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class NodeDefinitionVersionRepositoryImpl implements NodeDefinitionVersionRepository {
    private final NodeDefinitionVersionMapper nodeDefinitionVersionMapper;

    public NodeDefinitionVersionRepositoryImpl(NodeDefinitionVersionMapper nodeDefinitionVersionMapper) {
        this.nodeDefinitionVersionMapper = nodeDefinitionVersionMapper;
    }

    /**
     * 新增项目
     * @param ownerRef
     * @param ref
     * @param version
     * @return 查询结果
     */

    @Override
    public Optional<NodeDefinitionVersion> findByOwnerRefAndRefAndVersion(String ownerRef, String ref, String version) {
        return this.nodeDefinitionVersionMapper.findByOwnerRefAndRefAndVersion(ownerRef, ref, version);
    }

    /**
     * 新增项目
     * @param ownerRef
     * @param ref
     * @return 查询结果
     */

    @Override
    public List<NodeDefinitionVersion> findByOwnerRefAndRef(String ownerRef, String ref) {
        return this.nodeDefinitionVersionMapper.findByOwnerRefAndRef(ownerRef, ref);
    }

    /**
     * 新增项目
     * @param nodeDefinitionVersion
     * @return 查询结果
     */

    @Override
    public void saveOrUpdate(NodeDefinitionVersion nodeDefinitionVersion) {
        this.nodeDefinitionVersionMapper.saveOrUpdate(nodeDefinitionVersion);
    }

    /**
     * 新增项目
     * @param ownerRef
     * @param ref
     * @return 查询结果
     */

    @Override
    public void deleteByOwnerRefAndRef(String ownerRef, String ref) {
        this.nodeDefinitionVersionMapper.deleteByOwnerRefAndRef(ownerRef, ref);
    }
}
