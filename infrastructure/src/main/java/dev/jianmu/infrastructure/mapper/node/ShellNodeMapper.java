package dev.jianmu.infrastructure.mapper.node;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

/**
 * Shell 节点 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.node 子包，提供 Shell 节点定义表的数据库操作。
 * 以 JSON 字符串形式存储和读取 Shell 节点数据。
 * </p>
 *
 * @author Ethan Liu
 */
public interface ShellNodeMapper {

    /**
     * 新增 Shell 节点定义
     *
     * @param id        Shell 节点ID
     * @param shellNode Shell 节点 JSON 字符串
     */
    @Insert("insert into shell_node_def(id, shell_node) values(#{id}, #{shellNode})")
    void add(@Param("id") String id, @Param("shellNode") String shellNode);

    /**
     * 根据ID查找 Shell 节点定义
     *
     * @param id Shell 节点ID
     * @return Shell 节点 JSON 字符串
     */
    @Select("select shell_node from shell_node_def where id = #{id}")
    @Result(column = "shell_node", property = "shellNode")
    Optional<String> findById(String id);
}
