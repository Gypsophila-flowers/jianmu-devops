package dev.jianmu.infrastructure.mapper.workflow;

import dev.jianmu.infrastructure.typehandler.NodeSetTypeHandler;
import dev.jianmu.infrastructure.typehandler.ParameterSetTypeHandler;
import dev.jianmu.infrastructure.typehandler.StringListTypeHandler;
import dev.jianmu.workflow.aggregate.definition.Workflow;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;


/**
 * 流程定义 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.workflow 子包，提供流程定义表的数据库操作。
 * 支持流程定义的增删查，使用自定义 TypeHandler 处理复杂字段序列化。
 * </p>
 *
 * @author Ethan Liu
 */
public interface WorkflowMapper {

    /**
     * 根据流程引用和版本查找流程实例
     * @param refVersion
     * @return
     */

    @Select("select * from workflow where ref_version = #{refVersion}")
    @Result(column = "caches", property = "caches", typeHandler = StringListTypeHandler.class)
    @Result(column = "nodes", property = "nodes", typeHandler = NodeSetTypeHandler.class)
    @Result(column = "global_parameters", property = "globalParameters", typeHandler = ParameterSetTypeHandler.class)
    @Result(column = "dsl_text", property = "dslText")
    @Result(column = "created_time", property = "createdTime")
    Optional<Workflow> findByRefAndVersion(String refVersion);

    /**
     * unknown
     * @param separator='
     * @param close='
     * @return
     */

    @Select("<script>" +
            "select * from workflow WHERE `ref_version` IN " +
            "<foreach collection='refVersions' item='i'  open='(' separator=',' close=')'>#{i}" +
            "</foreach>" +
            "</script>")
    @Result(column = "caches", property = "caches", typeHandler = StringListTypeHandler.class)
    @Result(column = "nodes", property = "nodes", typeHandler = NodeSetTypeHandler.class)
    @Result(column = "global_parameters", property = "globalParameters", typeHandler = ParameterSetTypeHandler.class)
    @Result(column = "dsl_text", property = "dslText")
    @Result(column = "created_time", property = "createdTime")
    List<Workflow> findByRefAndVersions(@Param("refVersions") List<String> refVersions);

    /**
     * 根据引用查找Git仓库
     * @param ref Git仓库引用
     * @return 查询结果
     */
    @Select("select * from workflow where ref = #{ref}")
    @Result(column = "caches", property = "caches", typeHandler = StringListTypeHandler.class)
    @Result(column = "nodes", property = "nodes", typeHandler = NodeSetTypeHandler.class)
    @Result(column = "global_parameters", property = "globalParameters", typeHandler = ParameterSetTypeHandler.class)
    @Result(column = "dsl_text", property = "dslText")
    @Result(column = "created_time", property = "createdTime")
    List<Workflow> findByRef(String ref);

    /**
     * 新增
     * @return
     */

    @Insert("insert into workflow(ref_version, ref, version, type, tag, name, description, caches, nodes, global_parameters, dsl_text, created_time)" +
            "values('${ref + version}', #{ref}, #{version}, #{type}, #{tag}, #{name}, #{description}, " +
            "#{caches, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.StringListTypeHandler}, " +
            "#{nodes, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.NodeSetTypeHandler}, " +
            "#{globalParameters, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.ParameterSetTypeHandler}, " +
            "#{dslText}, #{createdTime})")
    void add(Workflow workflow);

    /**
     * deleteByRefAndVersion
     * @param refVersion
     */

    @Delete("delete from workflow where ref_version = #{refVersion}")
    void deleteByRefAndVersion(String refVersion);

    /**
     * deleteByRef
     * @param ref
     */

    @Delete("delete from workflow where ref = #{ref}")
    void deleteByRef(String ref);
}
