package dev.jianmu.infrastructure.mapper.project;

import dev.jianmu.project.aggregate.ProjectGroup;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 项目组 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.project 子包，提供项目组表的数据库操作。
 * 支持项目组的增删改查，支持排序和项目计数管理。
 * </p>
 *
 * @author Daihw
 */
public interface ProjectGroupMapper {
    /**
     * 新增
     * @return
     */

    @Insert("insert into project_group(id, name, description, sort, is_show, project_count, created_time, last_modified_time) " +
            "values(#{id}, #{name}, #{description}, #{sort}, #{isShow}, #{projectCount}, #{createdTime}, #{lastModifiedTime})")
    void add(ProjectGroup projectGroup);

    /**
     * unknown
     * @param `id`
     * @param `name`
     * @param `description`
     * @param `sort`
     * @param `is_show`
     * @param `project_count`
     * @param `created_time`
     * @param `last_modified_time`
     * @return
     */

    @Insert("<script>" +
            "INSERT INTO `project_group`(`id`, `name`, `description`, `sort`, `is_show`, `project_count`, `created_time`, `last_modified_time`) VALUES" +
            " <foreach collection='projectGroups' item='i' separator=','>" +
            "   (#{i.id}, #{i.name}, #{i.description}, #{i.sort}, #{i.isShow}, #{i.projectCount}, #{i.createdTime}, #{i.lastModifiedTime})" +
            " </foreach>" +
            "</script>")
    void addAll(@Param("projectGroups") List<ProjectGroup> projectGroups);

    /**
     * 根据ID删除Worker
     * @param id WorkerID
     */
    @Delete("delete from project_group where id = #{id}")
    void deleteById(String id);

    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from project_group where id = #{id}")
    @Result(column = "is_show", property = "isShow")
    @Result(column = "project_count", property = "projectCount")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "last_modified_time", property = "lastModifiedTime")
    Optional<ProjectGroup> findById(String id);

    /**
     * 查询所有项目组并按排序升序
     * @return 查询结果
     */
    @Select("select * from project_group order by sort")
    @Result(column = "is_show", property = "isShow")
    @Result(column = "project_count", property = "projectCount")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "last_modified_time", property = "lastModifiedTime")
    List<ProjectGroup> findAllOrderBySort();

    /**
     * 更新项目组
     * @param projectGroup 项目组对象
     */
    @Update("update project_group set name=#{name}, description=#{description}, is_show=#{isShow}, last_modified_time=#{lastModifiedTime} where id=#{id}")
    void update(ProjectGroup projectGroup);

    /**
     * 查询排序值在指定范围内的记录
     * @param @Param("originSort"
     * @return
     */

    @Select("select * from project_group where sort between #{originSort} and #{targetSort} order by sort")
    @Result(column = "is_show", property = "isShow")
    @Result(column = "project_count", property = "projectCount")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "last_modified_time", property = "lastModifiedTime")
    List<ProjectGroup> findAllBySortBetween(@Param("originSort") Integer originSort, @Param("targetSort") Integer targetSort);

    /**
     * 查询排序值最大的项目组
     * @return 查询结果
     */
    @Select("select * from project_group order by sort desc limit 1")
    @Result(column = "is_show", property = "isShow")
    @Result(column = "project_count", property = "projectCount")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "last_modified_time", property = "lastModifiedTime")
    Optional<ProjectGroup> findBySortMax();

    /**
     * 增加项目计数
     * @param @Param("projectGroupId"
     */

    @Update("update project_group set project_count = project_count + ${count} where id = #{projectGroupId}")
    void addProjectCountById(@Param("projectGroupId") String projectGroupId, @Param("count") int count);

    /**
     * 减少项目计数
     * @param @Param("projectGroupId"
     */

    @Update("update project_group set project_count = project_count - ${count} where id = #{projectGroupId}")
    void subProjectCountById(@Param("projectGroupId") String projectGroupId, @Param("count") int count);

    /**
     * unknown
     * @param separator='
     * @param close='
     * @return
     */

    @Delete("<script>" +
            "DELETE FROM `project_group` WHERE `id` IN " +
            "<foreach collection='ids' item='i'  open='(' separator=',' close=')'>#{i}" +
            "</foreach>" +
            "</script>")
    void deleteByIdIn(@Param("ids") List<String> ids);

    /**
     * 根据名称查找项目
     * @param name 项目名称
     * @return 查询结果
     */
    @Select("select * from project_group where name = #{name}")
    @Result(column = "is_show", property = "isShow")
    @Result(column = "project_count", property = "projectCount")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "last_modified_time", property = "lastModifiedTime")
    Optional<ProjectGroup> findByName(String name);
}
