package dev.jianmu.infrastructure.mybatis.node;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import dev.jianmu.infrastructure.mapper.node.NodeDefinitionMapper;
import dev.jianmu.node.definition.aggregate.NodeDefinition;
import dev.jianmu.node.definition.repository.NodeDefinitionRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 节点定义仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.node 子包，基于 MyBatis 实现 {@link NodeDefinitionRepository}。
 * 提供节点定义的查询、保存和删除功能，支持分页查询。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class NodeDefinitionRepositoryImpl implements NodeDefinitionRepository {
    private final NodeDefinitionMapper nodeDefinitionMapper;

    public NodeDefinitionRepositoryImpl(NodeDefinitionMapper nodeDefinitionMapper) {
        this.nodeDefinitionMapper = nodeDefinitionMapper;
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<NodeDefinition> findById(String id) {
        return this.nodeDefinitionMapper.findById(id);
    }


    public PageInfo<NodeDefinition> findPage(int pageNum, int pageSize, String ownerRef, String name) {
        return PageHelper.startPage(pageNum, pageSize)
                .doSelectPageInfo(() -> this.nodeDefinitionMapper.findPage(ownerRef, name));
    }

    /**
     * 新增项目
     * @param nodeDefinition
     * @return 查询结果
     */

    @Override
    public void saveOrUpdate(NodeDefinition nodeDefinition) {
        this.nodeDefinitionMapper.saveOrUpdate(nodeDefinition);
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public void deleteById(String id) {
        this.nodeDefinitionMapper.deleteById(id);
    }
}
