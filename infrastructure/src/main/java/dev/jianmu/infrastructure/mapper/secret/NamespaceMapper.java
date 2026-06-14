package dev.jianmu.infrastructure.mapper.secret;

import dev.jianmu.secret.aggregate.Namespace;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 命名空间 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.secret 子包，提供密钥命名空间表的数据库操作。
 * 支持命名空间的增删查和修改时间更新。
 * </p>
 *
 * @author Ethan Liu
 */
public interface NamespaceMapper {
    /**
     * 新增
     * @return
     */

    @Insert("insert into secret_namespace(name, description, created_time, last_modified_time) " +
            "values(#{name}, #{description}, #{createdTime}, #{lastModifiedTime})")
    void add(Namespace namespace);

    /**
     * 根据名称删除命名空间
     * @param name 命名空间名称
     */
    @Delete("delete from secret_namespace where name = #{name}")
    void delete(String name);

    /**
     * 根据名称查找项目
     * @param name 项目名称
     * @return 查询结果
     */
    @Select("select * from secret_namespace where name = #{name}")
    Optional<Namespace> findByName(String name);

    /**
     * updateLastModifiedTime
     * @param namespace
     */

    @Update("update secret_namespace set last_modified_time = #{lastModifiedTime} where name = #{name}")
    void updateLastModifiedTime(Namespace namespace);

    /**
     * 查询所有项目
     * @return 查询结果
     */
    @Select("SELECT * FROM `secret_namespace`")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "last_modified_time", property = "lastModifiedTime")
    List<Namespace> findAll();
}
