package dev.jianmu.infrastructure.mapper.workflow;

import dev.jianmu.workflow.aggregate.process.ProcessStatus;
import dev.jianmu.workflow.aggregate.process.WorkflowInstance;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 流程实例 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.workflow 子包，提供流程实例表的数据库操作。
 * 支持流程实例的增删改查，包含基于行级锁的运行状态更新和分页查询。
 * </p>
 *
 * @author Ethan Liu
 */
public interface WorkflowInstanceMapper {

    /**
     * unknown
     * @param close='
     * @return
     */

    @Select("<script>" +
            "SELECT * FROM workflow_instance " +
            "<where>" +
            " workflow_ref = #{workflowRef} AND status IN " +
            " <foreach collection='statuses' item='item' open='(' close=')' separator=','> #{item} " +
            " </foreach>" +
            "</where>" +
            " order by serial_no" +
            "</script>")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    List<WorkflowInstance> findByRefAndVersionAndStatuses(
            @Param("workflowRef") String workflowRef,
            @Param("statuses") List<ProcessStatus> statuses
    );

    /**
     * findByRefAndStatusAndSerialNoMin
     * @param @Param("workflowRef"
     * @return
     */

    @Select("select * from workflow_instance where workflow_ref = #{workflowRef} and status = #{status} order by serial_no limit 1")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    Optional<WorkflowInstance> findByRefAndStatusAndSerialNoMin(@Param("workflowRef") String workflowRef, @Param("status") ProcessStatus status);

    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from workflow_instance where id = #{instanceId}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    Optional<WorkflowInstance> findById(String instanceId);

    /**
     * 根据触发器ID查找任务实例
     * @param triggerId 触发器ID
     * @return 查询结果
     */
    @Select("select * from workflow_instance where trigger_id = #{triggerId}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    Optional<WorkflowInstance> findByTriggerId(String triggerId);

    /**
     * 新增
     * @return
     */

    @Insert("insert into workflow_instance(id, serial_no, trigger_id, trigger_type, name, description, run_mode, status, workflow_ref, workflow_version, occurred_time, start_time, suspended_time, end_time, _version) " +
            "values(#{wk.id},#{wk.serialNo},#{wk.triggerId},#{wk.triggerType},#{wk.name},#{wk.description},#{wk.runMode},#{wk.status},#{wk.workflowRef},#{wk.workflowVersion}," +
            "#{wk.occurredTime},#{wk.startTime},#{wk.suspendedTime},#{wk.endTime},#{version})")
    boolean add(@Param("wk") WorkflowInstance workflowInstance, @Param("version") int version);

    /**
     * 保存最近执行记录
     * @param projectLastExecution 最近执行记录对象
     */
    @Update("update workflow_instance " +
            "set run_mode=#{wk.runMode},status=#{wk.status},start_time=#{wk.startTime}," +
            "suspended_time=#{wk.suspendedTime},end_time=#{wk.endTime},_version= _version+1 " +
            "where id = #{wk.id}")
    void save(@Param("wk") WorkflowInstance workflowInstance);

    /**
     * running
     * @param @Param("wk"
     * @return
     */

    @Update("update workflow_instance " +
            "set run_mode=#{wk.runMode},status=#{wk.status},start_time=#{wk.startTime}," +
            "suspended_time=#{wk.suspendedTime},end_time=#{wk.endTime},_version= _version+1 " +
            "where id = #{wk.id} and `status` != #{wk.status}")
    boolean running(@Param("wk") WorkflowInstance workflowInstance);

    /**
     * 根据流程引用删除流程实例
     * @param workflowRef 流程引用
     */
    @Delete("delete from workflow_instance where workflow_ref=#{workflowRef}")
    void deleteByWorkflowRef(String workflowRef);

    /**
     * 根据ID删除Worker
     * @param id WorkerID
     */
    @Delete("delete from workflow_instance where id=#{id}")
    void deleteById(String id);

    /**
     * 根据引用查找Git仓库
     * @param ref Git仓库引用
     * @return 查询结果
     */
    @Select("select * from workflow_instance where workflow_ref = #{workflowRef}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    List<WorkflowInstance> findByRef(@Param("workflowRef") String workflowRef);

    /**
     * findByRefOffset
     * @param @Param("workflowRef"
     * @return
     */

    @Select("SELECT * FROM workflow_instance where workflow_ref=#{workflowRef} and serial_no <= ((select max(serial_no) from workflow_instance where workflow_ref=#{workflowRef}) - #{offset})")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    List<WorkflowInstance> findByRefOffset(@Param("workflowRef") String workflowRef, @Param("offset") long offset);

    /**
     * 查询所有项目
     * @return 查询结果
     */
    @Select("select * from workflow_instance")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    List<WorkflowInstance> findAll(
            @Param("pageNum") int pageNum,
            @Param("pageSize") int pageSize
    );

    /**
     * isBlank
     * @return
     */

    @Select("<script>" +
            "SELECT * FROM `workflow_instance` " +
            "<where>" +
            "<if test='status != null'>status = #{status}</if>" +
            "<if test='!id.isBlank()'> AND `id` like concat('%', #{id}, '%')</if>" +
            "<if test='!name.isBlank()'> AND `name` like concat('%', #{name}, '%')</if>" +
            "<if test='!workflowVersion.isBlank()'> AND `workflow_version` like concat('%', #{workflowVersion}, '%')</if>" +
            "</where>" +
            " order by end_time desc" +
            "</script>")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    List<WorkflowInstance> findAllPage(
            @Param("id") String id,
            @Param("name") String name,
            @Param("workflowVersion") String workflowVersion,
            @Param("status") ProcessStatus status
    );

    /**
     * 根据流程引用查找项目
     * @param workflowRef 流程引用
     * @return 查询结果
     */
    @Select("select * from workflow_instance where workflow_ref = #{workflowRef} order by serial_no desc limit #{offset}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    List<WorkflowInstance> findByWorkflowRef(@Param("workflowRef") String workflowRef, @Param("offset") long offset);

    /**
     * 根据流程引用查找最大序列号的流程实例
     * @param @Param("workflowRef"
     * @return
     */

    @Select("select * from workflow_instance where workflow_ref = #{workflowRef} order by serial_no desc limit 1")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    Optional<WorkflowInstance> findByRefAndSerialNoMax(@Param("workflowRef") String workflowRef);

    /**
     * findPageByWorkflowRef
     * @param workflowRef
     * @return
     */

    @Select("select * from workflow_instance where workflow_ref = #{workflowRef} order by serial_no desc")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    List<WorkflowInstance> findPageByWorkflowRef(String workflowRef);

    /**
     * max
     * @param max(serial_no
     * @return
     */

    @Select("select * from workflow_instance where workflow_ref = #{workflowRef} and status in ('RUNNING', 'SUSPENDED') " +
            "and serial_no <= ((select max(serial_no) from workflow_instance where workflow_ref=#{workflowRef}) - #{offset}) order by serial_no desc")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "run_mode", property = "runMode")
    @Result(column = "occurred_time", property = "occurredTime")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "suspended_time", property = "suspendedTime")
    @Result(column = "end_time", property = "endTime")
    List<WorkflowInstance> findByWorkflowAndRunningStatusOffset(@Param("workflowRef") String workflowRef, @Param("offset") Long offset);
}
