package dev.jianmu.infrastructure.mapper.node;

import dev.jianmu.node.definition.aggregate.NodeDefinition;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 节点定义 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.node 子包，提供节点定义表的数据库操作。
 * 支持节点定义的查询、保存或更新和删除，支持分页查询。
 * </p>
 *
 * @author Ethan Liu
 */
public interface NodeDefinitionMapper {
    /**
     * 根据ID查找节点定义
     *
     * @param id 节点定义ID
     * @return 节点定义对象
     */
    @Select("SELECT * FROM hub_node_definition WHERE id = #{id}")
    @Result(column = "owner_name", property = "ownerName")
    @Result(column = "owner_type", property = "ownerType")
    @Result(column = "owner_ref", property = "ownerRef")
    @Result(column = "creator_name", property = "creatorName")
    @Result(column = "creator_ref", property = "creatorRef")
    @Result(column = "source_link", property = "sourceLink")
    @Result(column = "document_link", property = "documentLink")
    Optional<NodeDefinition> findById(String id);

    /**
     * 分页查询节点定义，支持按所有者引用和名称模糊过滤
     *
     * @param ownerRef 所有者引用，可为 null
     * @param name     节点名称，可为 null
     * @return 节点定义列表
     */
    @Select("<script>" +
            "SELECT * FROM `hub_node_definition` " +
            "<where>" +
            "<if test='ownerRef != null'> AND `owner_ref` = #{ownerRef}</if>" +
            "<if test='name != null'> AND `name` like concat('%', #{name}, '%')</if>" +
            "</where>" +
            "</script>")
    @Result(column = "owner_name", property = "ownerName")
    @Result(column = "owner_type", property = "ownerType")
    @Result(column = "owner_ref", property = "ownerRef")
    @Result(column = "creator_name", property = "creatorName")
    @Result(column = "creator_ref", property = "creatorRef")
    @Result(column = "source_link", property = "sourceLink")
    @Result(column = "document_link", property = "documentLink")
    List<NodeDefinition> findPage(@Param("ownerRef") String ownerRef, @Param("name") String name);

    /**
     * 保存或更新节点定义，若ID已存在则更新
     *
     * @param nodeDefinition 节点定义对象
     */
    @Insert("insert into hub_node_definition(id, icon, name, owner_name, owner_type, owner_ref, creator_name, creator_ref, type, description, ref, source_link, document_link, deprecated) " +
            "values(#{id}, #{icon}, #{name}, #{ownerName}, #{ownerType}, #{ownerRef}, #{creatorName}, #{creatorRef}, #{type}, #{description}, #{ref}, #{sourceLink}, #{documentLink}, #{deprecated})" +
            " ON DUPLICATE KEY UPDATE " +
            "icon=#{icon}, name=#{name}, owner_name=#{ownerName}, owner_type=#{ownerType}, owner_ref=#{ownerRef}, creator_name=#{creatorName}, creator_ref=#{creatorRef}, type=#{type}, description=#{description}, ref=#{ref}, source_link=#{sourceLink}, document_link=#{documentLink}, deprecated=#{deprecated}")
    void saveOrUpdate(NodeDefinition nodeDefinition);

    /**
     * 根据ID删除节点定义
     *
     * @param id 节点定义ID
     */
    @Delete("delete from hub_node_definition where id = #{id}")
    void deleteById(String id);
}
