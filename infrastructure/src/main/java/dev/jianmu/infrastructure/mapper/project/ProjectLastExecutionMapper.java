package dev.jianmu.infrastructure.mapper.project;

import dev.jianmu.project.aggregate.ProjectLastExecution;
import org.apache.ibatis.annotations.*;

import java.util.Optional;

/**
 * 项目最近执行记录 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.project 子包，提供项目最近执行记录表的数据库操作。
 * 支持执行记录的增删改查。
 * </p>
 *
 * @author Daihw
 */
@Mapper
public interface ProjectLastExecutionMapper {
    /**
     * 新增项目
     * @param project 项目对象
     */
    @Insert("INSERT INTO `jm_project_last_execution`(`workflow_ref`) values(#{workflowRef})")
    void add(ProjectLastExecution projectLastExecution);

    /**
     * 更新项目组
     * @param projectGroup 项目组对象
     */
    @Update("UPDATE `jm_project_last_execution` SET `workflow_instance_id` = #{workflowInstanceId}, `serial_no` = #{serialNo}, " +
            "`occurred_time` = #{occurredTime},`start_time` = #{startTime}, `status` = #{status}, `end_time` = #{endTime}, `suspended_time` = #{suspendedTime} " +
            "WHERE `workflow_ref` = #{workflowRef}")
    void update(ProjectLastExecution projectLastExecution);

    /**
     * deleteByRef
     * @param workflowRef
     */

    @Delete("DELETE FROM `jm_project_last_execution` WHERE `workflow_ref` = #{workflowRef}")
    void deleteByRef(String workflowRef);

    /**
     * 根据引用查找Git仓库
     * @param ref Git仓库引用
     * @return 查询结果
     */
    @Select("SELECT * FROM `jm_project_last_execution` WHERE `workflow_ref` = #{workflowRef}")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_instance_id", property = "workflowInstanceId")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    Optional<ProjectLastExecution> findByRef(String workflowRef);
}
