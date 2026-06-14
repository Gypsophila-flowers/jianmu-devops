package dev.jianmu.infrastructure.mapper.project;

import dev.jianmu.project.aggregate.ProjectLinkGroup;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 项目-项目组关联 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.project 子包，提供项目与项目组关联表的数据库操作。
 * 支持关联的增删查，支持排序范围查询和批量操作。
 * </p>
 *
 * @author Daihw
 */
public interface ProjectLinkGroupMapper {
    /**
     * VALUES
     * @return
     */

    @Insert("insert into project_link_group(id, project_id, project_group_id, sort, created_time) " +
            "VALUES(#{id}, #{projectId}, #{projectGroupId}, #{sort}, #{createdTime})")
    void add(ProjectLinkGroup projectLinkGroup);

    /**
     * unknown
     * @param `id`
     * @param `project_id`
     * @param `project_group_id`
     * @param `sort`
     * @param `created_time`
     * @return
     */

    @Insert("<script>" +
            "INSERT INTO `project_link_group`(`id`, `project_id`, `project_group_id`, `sort`, `created_time`) VALUES" +
            " <foreach collection='projectLinkGroups' item='i' separator=','>" +
            "   (#{i.id}, #{i.projectId}, #{i.projectGroupId}, #{i.sort}, #{i.createdTime})" +
            " </foreach>" +
            "</script>")
    void addAll(@Param("projectLinkGroups") List<ProjectLinkGroup> projectLinkGroups);

    /**
     * 根据项目组ID查询所有项目ID
     * @param groupId 项目组ID
     * @return 查询结果
     */
    @Select("select project_id from project_link_group where project_group_id = #{groupId}")
    List<String> findAllProjectIdByGroupId(String groupId);

    /**
     * 查找项目组内排序最大的关联
     * @param projectGroupId 项目组ID
     * @return 查询结果
     */
    @Select("select * from project_link_group where project_group_id = #{projectGroupId} order by sort desc limit 1")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "project_group_id", property = "projectGroupId")
    @Result(column = "created_time", property = "createdTime")
    Optional<ProjectLinkGroup> findByProjectGroupIdAndSortMax(String projectGroupId);

    /**
     * 根据项目组ID删除关联
     * @param projectGroupId 项目组ID
     */
    @Delete("delete from project_link_group where project_group_id = #{projectGroupId}")
    void deleteByProjectGroupId(String projectGroupId);

    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from project_link_group where id = #{projectLinkGroupId}")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "project_group_id", property = "projectGroupId")
    @Result(column = "created_time", property = "createdTime")
    Optional<ProjectLinkGroup> findById(String projectLinkGroupId);

    /**
     * 根据ID删除Worker
     * @param id WorkerID
     */
    @Delete("delete from project_link_group where id = #{projectLinkGroupId}")
    void deleteById(String projectLinkGroupId);

    /**
     * unknown
     * @param separator='
     * @param close='
     * @return
     */

    @Delete("<script>" +
            "DELETE FROM `project_link_group` WHERE `id` IN " +
            "<foreach collection='projectLinkGroupIds' item='i'  open='(' separator=',' close=')'>#{i}" +
            "</foreach>" +
            "</script>")
    void deleteByIdIn(@Param("projectLinkGroupIds") List<String> projectLinkGroupIds);

    /**
     * 查询指定项目组内排序值在范围内的关联记录
     * @param @Param("projectGroupId"
     * @return
     */

    @Select("select * from project_link_group where project_group_id = #{projectGroupId} and sort between #{originSort} and #{targetSort} order by sort")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "project_group_id", property = "projectGroupId")
    @Result(column = "created_time", property = "createdTime")
    List<ProjectLinkGroup> findAllByGroupIdAndSortBetween(@Param("projectGroupId") String projectGroupId,
                                                          @Param("originSort") Integer originSort,
                                                          @Param("targetSort") Integer targetSort);

    /**
     * 根据项目ID查找关联
     * @param projectId 项目ID
     * @return 查询结果
     */
    @Select("select * from project_link_group where project_id = #{projectId}")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "project_group_id", property = "projectGroupId")
    @Result(column = "created_time", property = "createdTime")
    Optional<ProjectLinkGroup> findByProjectId(String projectId);

    /**
     * 根据项目组ID和项目ID查找关联记录
     * @param @Param("groupId"
     * @return
     */

    @Select("select * from project_link_group where project_group_id = #{groupId} and project_id = #{projectId}")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "project_group_id", property = "projectGroupId")
    @Result(column = "created_time", property = "createdTime")
    Optional<ProjectLinkGroup> findByGroupIdAndProjectId(@Param("groupId") String groupId, @Param("projectId") String projectId);

    /**
     * 根据项目组ID查询所有关联
     * @param groupId 项目组ID
     * @return 查询结果
     */
    @Select("<script>" +
            "SELECT * FROM `project_link_group` " +
            "<if test='groupId != null'> WHERE `project_group_id` = #{groupId}</if>" +
            "</script>")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "project_group_id", property = "projectGroupId")
    @Result(column = "created_time", property = "createdTime")
    List<ProjectLinkGroup> findAllByGroupId(String groupId);

    /**
     * unknown
     * @param separator='
     * @param close='
     * @return
     */

    @Select("<script>" +
            "SELECT * FROM `project_link_group` where `project_id` IN " +
            "<foreach collection='projectIds' item='i'  open='(' separator=',' close=')'>#{i}" +
            "</foreach>" +
            "</script>")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "project_group_id", property = "projectGroupId")
    @Result(column = "created_time", property = "createdTime")
    List<ProjectLinkGroup> findAllByProjectIdIn(@Param("projectIds") List<String> projectIds);
}
