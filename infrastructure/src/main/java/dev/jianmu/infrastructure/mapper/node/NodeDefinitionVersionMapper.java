package dev.jianmu.infrastructure.mapper.node;

import dev.jianmu.infrastructure.typehandler.NodeParameterListTypeHandler;
import dev.jianmu.node.definition.aggregate.NodeDefinitionVersion;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 节点定义版本 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.node 子包，提供节点定义版本表的数据库操作。
 * 支持节点定义版本的查询、保存或更新和删除，使用 NodeParameterListTypeHandler 处理参数列表序列化。
 * </p>
 *
 * @author Ethan Liu
 */
public interface NodeDefinitionVersionMapper {
    /**
     * 根据所有者引用、节点引用和版本号查找节点定义版本
     *
     * @param ownerRef 所有者引用
     * @param ref      节点定义引用
     * @param version  版本号
     * @return 节点定义版本对象
     */
    @Select("SELECT * FROM hub_node_definition_version WHERE owner_ref = #{ownerRef} and ref = #{ref} and version = #{version}")
    @Result(column = "result_file", property = "resultFile")
    @Result(column = "owner_ref", property = "ownerRef")
    @Result(column = "creator_name", property = "creatorName")
    @Result(column = "creator_ref", property = "creatorRef")
    @Result(column = "input_parameters", property = "inputParameters", typeHandler = NodeParameterListTypeHandler.class)
    @Result(column = "output_parameters", property = "outputParameters", typeHandler = NodeParameterListTypeHandler.class)
    Optional<NodeDefinitionVersion> findByOwnerRefAndRefAndVersion(@Param("ownerRef") String ownerRef, @Param("ref") String ref, @Param("version") String version);

    /**
     * 根据所有者引用和节点引用查找所有版本的节点定义版本列表
     *
     * @param ownerRef 所有者引用
     * @param ref      节点定义引用
     * @return 节点定义版本列表
     */
    @Select("SELECT * FROM hub_node_definition_version WHERE owner_ref = #{ownerRef} and ref = #{ref}")
    @Result(column = "result_file", property = "resultFile")
    @Result(column = "owner_ref", property = "ownerRef")
    @Result(column = "creator_name", property = "creatorName")
    @Result(column = "creator_ref", property = "creatorRef")
    @Result(column = "input_parameters", property = "inputParameters", typeHandler = NodeParameterListTypeHandler.class)
    @Result(column = "output_parameters", property = "outputParameters", typeHandler = NodeParameterListTypeHandler.class)
    List<NodeDefinitionVersion> findByOwnerRefAndRef(@Param("ownerRef") String ownerRef, @Param("ref") String ref);

    /**
     * 保存或更新节点定义版本，若ID已存在则更新
     *
     * @param nodeDefinitionVersion 节点定义版本对象
     */
    @Insert("insert into hub_node_definition_version(id, owner_ref, ref, creator_name, creator_ref, version, description, result_file, input_parameters, output_parameters, spec) " +
            "values(#{id}, #{ownerRef}, #{ref}, #{creatorName}, #{creatorRef}, #{version}, #{description}, #{resultFile}, " +
            "#{inputParameters, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.NodeParameterListTypeHandler}, " +
            "#{outputParameters, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.NodeParameterListTypeHandler}, " +
            "#{spec})" +
            " ON DUPLICATE KEY UPDATE " +
            "owner_ref=#{ownerRef}, ref=#{ref}, creator_name=#{creatorName}, creator_ref=#{creatorRef}, version=#{version}, result_file=#{resultFile}, " +
            "input_parameters=#{inputParameters, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.NodeParameterListTypeHandler}, " +
            "output_parameters=#{outputParameters, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.NodeParameterListTypeHandler}, " +
            "spec=#{spec}")
    void saveOrUpdate(NodeDefinitionVersion nodeDefinitionVersion);

    /**
     * 根据所有者引用和节点引用删除节点定义版本
     *
     * @param ownerRef 所有者引用
     * @param ref      节点定义引用
     */
    @Delete("delete from hub_node_definition_version where owner_ref = #{ownerRef} and ref = #{ref}")
    void deleteByOwnerRefAndRef(@Param("ownerRef") String ownerRef, @Param("ref") String ref);
}
