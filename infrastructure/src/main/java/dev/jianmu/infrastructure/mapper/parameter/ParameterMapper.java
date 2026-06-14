package dev.jianmu.infrastructure.mapper.parameter;

import dev.jianmu.workflow.aggregate.parameter.*;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * 参数 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.parameter 子包，提供参数表的数据库操作。
 * 支持参数的批量新增、按ID批量查询和批量删除，使用 TypeDiscriminator 按类型区分参数子类。
 * </p>
 *
 * @author Ethan Liu
 */
public interface ParameterMapper {
    /**
     * 批量新增参数
     *
     * @param parameters 参数列表
     */
    @Insert("<script>" +
            "insert into parameter(id, type, value, `default`) values" +
            "<foreach collection='parameters' item='i' index='index' separator=','>" +
            "(#{i.id}, #{i.type}, convert(#{i.value}, BINARY), #{i.isDefault})" +
            "</foreach>" +
            " </script>")
    void addAll(@Param("parameters") List<Parameter> parameters);

    /**
     * 根据ID集合批量查询参数，按类型区分参数子类
     *
     * @param ids 参数ID集合
     * @return 参数列表
     */
    @Select("<script>" +
            "SELECT * FROM `parameter` WHERE `id` IN" +
            "<foreach collection='ids' item='item' open='(' separator=',' close=')'> #{item}" +
            "</foreach>" +
            "</script>")
    @TypeDiscriminator(column = "type", javaType = String.class, cases = {
            @Case(value = "STRING", type = StringParameter.class, constructArgs = {
                    @Arg(column = "value", javaType = String.class)
            }, results = {
                    @Result(column = "value", javaType = String.class)
            }),
            @Case(value = "SECRET", type = SecretParameter.class, constructArgs = {
                    @Arg(column = "value", javaType = String.class)
            }, results = {
                    @Result(column = "value", javaType = String.class)
            }),
            @Case(value = "NUMBER", type = NumberParameter.class, constructArgs = {
                    @Arg(column = "value", javaType = BigDecimal.class)
            }, results = {
                    @Result(column = "value", javaType = BigDecimal.class)
            }),
            @Case(value = "BOOL", type = BoolParameter.class, constructArgs = {
                    @Arg(column = "value", javaType = Boolean.class)
            }, results = {
                    @Result(column = "value", javaType = Boolean.class)
            })
    })
    List<Parameter> findByIds(@Param("ids") Set<String> ids);

    /**
     * 批量删除非默认参数
     *
     * @param ids 待删除的参数ID列表
     */
    @Delete("<script>" +
        "delete from parameter " +
        "where `id` IN <foreach collection='ids' item='item' open='(' separator=',' close=')'> #{item}</foreach> " +
        "and `default` = 0" +
        "</script>")
    void deleteByIdIn(@Param("ids") List<String> ids);
}
