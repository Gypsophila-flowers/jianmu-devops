package dev.jianmu.infrastructure.mapper.workflow;

import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 异步任务实例 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.workflow 子包，提供异步任务实例表的数据库操作。
 * 支持基于乐观锁的并发更新和批量插入。
 * </p>
 *
 * @author Ethan Liu
 */
public interface AsyncTaskInstanceMapper {
    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from async_task_instance where id = #{id}")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "workflow_instance_id", property = "workflowInstanceId")
    @Result(column = "failure_mode", property = "failureMode")
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "async_task_type", property = "asyncTaskType")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "next_target", property = "nextTarget")
    @Result(column = "activating_time", property = "activatingTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    @Result(column = "_version", property = "version")
    Optional<AsyncTaskInstance> findById(String id);

    /**
     * 根据任务实例ID查找参数
     * @param instanceId
     * @return
     */

    @Select("select * from async_task_instance where workflow_instance_id = #{instanceId}")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "workflow_instance_id", property = "workflowInstanceId")
    @Result(column = "failure_mode", property = "failureMode")
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "async_task_type", property = "asyncTaskType")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "next_target", property = "nextTarget")
    @Result(column = "activating_time", property = "activatingTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    @Result(column = "_version", property = "version")
    List<AsyncTaskInstance> findByInstanceId(String instanceId);

    /**
     * 根据触发器ID查找任务实例
     * @param triggerId 触发器ID
     * @return 查询结果
     */
    @Select("select * from async_task_instance where trigger_id = #{triggerId}")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "workflow_instance_id", property = "workflowInstanceId")
    @Result(column = "failure_mode", property = "failureMode")
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "async_task_type", property = "asyncTaskType")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "next_target", property = "nextTarget")
    @Result(column = "activating_time", property = "activatingTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    @Result(column = "_version", property = "version")
    List<AsyncTaskInstance> findByTriggerId(String triggerId);

    /**
     * 根据触发器ID和任务引用查找异步任务实例
     * @param @Param("triggerId"
     * @return
     */

    @Select("select * from async_task_instance where trigger_id = #{triggerId} and async_task_ref = #{taskRef}")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "workflow_instance_id", property = "workflowInstanceId")
    @Result(column = "failure_mode", property = "failureMode")
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "async_task_type", property = "asyncTaskType")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "next_target", property = "nextTarget")
    @Result(column = "activating_time", property = "activatingTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    @Result(column = "_version", property = "version")
    Optional<AsyncTaskInstance> findByTriggerIdAndTaskRef(@Param("triggerId") String triggerId, @Param("taskRef") String taskRef);

    /**
     * 新增
     * @return
     */

    @Insert("insert into async_task_instance(id, trigger_id, workflow_ref, workflow_version, workflow_instance_id, name, description, status, failure_mode, async_task_ref, async_task_type, serial_no, next_target, activating_time, start_time, end_time) " +
            "values(#{id}, #{triggerId}, #{workflowRef}, #{workflowVersion}, #{workflowInstanceId}, #{name}, #{description}, #{status}, #{failureMode}, #{asyncTaskRef}, #{asyncTaskType}, #{serialNo}, #{nextTarget}, #{activatingTime}, #{startTime}, #{endTime})")
    void add(AsyncTaskInstance asyncTaskInstance);

    /**
     * async_task_instance
     * @param id
     * @param trigger_id
     * @param workflow_ref
     * @param workflow_version
     * @param workflow_instance_id
     * @param name
     * @param description
     * @param status
     * @param failure_mode
     * @param async_task_ref
     * @param async_task_type
     * @param serial_no
     * @param next_target
     * @param activating_time
     * @param start_time
     * @param end_time
     * @return
     */

    @Insert("<script>" +
            "insert into async_task_instance(id, trigger_id, workflow_ref, workflow_version, workflow_instance_id, name, description, status, failure_mode, async_task_ref, async_task_type, serial_no, next_target, activating_time, start_time, end_time) values" +
            "<foreach collection='asyncTaskInstances' item='i' index='key' separator=','>" +
            "(#{i.id}, #{i.triggerId}, #{i.workflowRef}, #{i.workflowVersion}, #{i.workflowInstanceId}, #{i.name}, #{i.description}, #{i.status}, #{i.failureMode}, #{i.asyncTaskRef}, #{i.asyncTaskType}, #{i.serialNo}, #{i.nextTarget}, #{i.activatingTime}, #{i.startTime}, #{i.endTime})" +
            "</foreach>" +
            " </script>")
    void addAll(@Param("asyncTaskInstances") List<AsyncTaskInstance> asyncTaskInstances);

    /**
     * getVersion
     * @param id
     * @return
     */

    @Select("select _version from async_task_instance where id = #{id}")
    int getVersion(String id);

    /**
     * activateById
     * @param @Param("ati"
     * @return
     */

    @Update("update async_task_instance " +
            "set status=#{ati.status},serial_no=#{ati.serialNo}," +
            "next_target=#{ati.nextTarget},start_time=#{ati.startTime},end_time=#{ati.endTime},_version=#{ati.version} " +
            "where id = #{ati.id} and _version = #{version}")
    boolean activateById(@Param("ati") AsyncTaskInstance asyncTaskInstance, @Param("version") int version);

    /**
     * succeedById
     * @param @Param("ati"
     * @return
     */

    @Update("update async_task_instance " +
            "set status=#{ati.status},serial_no=#{ati.serialNo}," +
            "next_target=#{ati.nextTarget},start_time=#{ati.startTime},end_time=#{ati.endTime},_version=#{ati.version} " +
            "where id = #{ati.id} and _version = #{version}")
    boolean succeedById(@Param("ati") AsyncTaskInstance asyncTaskInstance, @Param("version") int version);

    /**
     * updateById
     * @param asyncTaskInstance
     */

    @Update("update async_task_instance set status=#{status}, serial_no=#{serialNo}, next_target=#{nextTarget}, start_time=#{startTime}, end_time=#{endTime}, _version=#{version} where id=#{id}")
    void updateById(AsyncTaskInstance asyncTaskInstance);

    /**
     * deleteByWorkflowInstanceId
     * @param workflowInstanceId
     */

    @Delete("delete from async_task_instance where workflow_instance_id = #{workflowInstanceId}")
    void deleteByWorkflowInstanceId(String workflowInstanceId);

    /**
     * 根据流程引用删除流程实例
     * @param workflowRef 流程引用
     */
    @Delete("delete from async_task_instance where workflow_ref = #{workflowRef}")
    void deleteByWorkflowRef(String workflowRef);
}
