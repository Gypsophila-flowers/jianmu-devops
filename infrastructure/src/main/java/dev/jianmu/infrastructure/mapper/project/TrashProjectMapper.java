package dev.jianmu.infrastructure.mapper.project;

import dev.jianmu.project.aggregate.Project;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

/**
 * 回收站项目 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.project 子包，提供回收站项目表的数据库操作。
 * 支持已删除项目的增删查，用于项目恢复功能。
 * </p>
 *
 * @author Daihw
 */
public interface TrashProjectMapper {
    /**
     * 新增
     * @return
     */

    @Insert("insert into jianmu_trash_project(id, dsl_source, dsl_type, enabled, mutable, trigger_type, git_repo_id, workflow_name, workflow_description, workflow_ref, workflow_version, steps, dsl_text, created_time, last_modified_by, last_modified_time, concurrent) " +
        "values(#{id}, #{dslSource}, #{dslType}, #{enabled}, #{mutable}, #{triggerType}, #{gitRepoId}, #{workflowName}, #{workflowDescription}, #{workflowRef}, #{workflowVersion}, #{steps}, #{dslText}, #{createdTime}, #{lastModifiedBy}, #{lastModifiedTime}, #{concurrent})")
    void add(Project project);

    /**
     * 根据流程引用删除流程实例
     * @param workflowRef 流程引用
     */
    @Delete("delete from jianmu_trash_project where workflow_ref = #{workflowRef}")
    void deleteByWorkflowRef(String workflowRef);

    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from jianmu_trash_project where id = #{id}")
    @Result(column = "workflow_name", property = "workflowName")
    @Result(column = "workflow_description", property = "workflowDescription")
    @Result(column = "dsl_source", property = "dslSource")
    @Result(column = "dsl_type", property = "dslType")
    @Result(column = "event_bridge_id", property = "eventBridgeId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "git_repo_id", property = "gitRepoId")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "dsl_text", property = "dslText")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "last_modified_by", property = "lastModifiedBy")
    @Result(column = "last_modified_time", property = "lastModifiedTime")
    Optional<Project> findById(String id);
}
