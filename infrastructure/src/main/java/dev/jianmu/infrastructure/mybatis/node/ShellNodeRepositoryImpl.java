package dev.jianmu.infrastructure.mybatis.node;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.infrastructure.mapper.node.ShellNodeMapper;
import dev.jianmu.node.definition.aggregate.ShellNode;
import dev.jianmu.node.definition.repository.ShellNodeRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Shell 节点仓储实现类
 * <p>
 * 属于 infrastructure 模块 mybatis.node 子包，基于 MyBatis 实现 {@link ShellNodeRepository}。
 * 提供 Shell 节点的批量新增和查询功能，使用 JSON 序列化存储节点数据。
 * </p>
 *
 * @author Ethan Liu
 */
@Repository
public class ShellNodeRepositoryImpl implements ShellNodeRepository {
    private final ShellNodeMapper shellNodeMapper;
    private final ObjectMapper mapper;

    public ShellNodeRepositoryImpl(ShellNodeMapper shellNodeMapper, ObjectMapper mapper) {
        this.shellNodeMapper = shellNodeMapper;
        this.mapper = mapper;
    }

    /**
     * 新增项目
     * @param shellNodes
     * @return 查询结果
     */

    @Override
    public void addAll(List<ShellNode> shellNodes) {
        shellNodes.forEach(shellNode -> {
            String s = null;
            try {
                s = this.mapper.writeValueAsString(shellNode);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
            this.shellNodeMapper.add(shellNode.getId(), s);
        });
    }

    /**
     * 新增项目
     * @param id
     * @return 查询结果
     */

    @Override
    public Optional<ShellNode> findById(String id) {
        return this.shellNodeMapper.findById(id)
                .map(s -> {
                    try {
                        return this.mapper.readValue(s, ShellNode.class);
                    } catch (JsonProcessingException e) {
                        e.printStackTrace();
                    }
                    return null;
                });
    }
}
