package dev.jianmu.infrastructure.mapper.task;

import dev.jianmu.infrastructure.typehandler.NodeInfoTypeHandler;
import dev.jianmu.task.aggregate.InstanceStatus;
import dev.jianmu.task.aggregate.TaskInstance;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 任务实例 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.task 子包，提供任务实例表的数据库操作。
 * 支持任务实例的增删改查，使用 NodeInfoTypeHandler 处理节点信息序列化，
 * 包含乐观锁并发控制。
 * </p>
 *
 * @author Ethan Liu
 */
public interface TaskInstanceMapper {
    /**
     * 新增
     * @param jdbcType=BLOB
     * @param typeHandler=dev.jianmu.infrastructure.typehandler.NodeInfoTypeHandler}
     * @return
     */

    @Insert("insert into task_instance(id, serial_no, def_key, node_info, async_task_ref, workflow_ref, workflow_version, business_id, trigger_id, start_time, end_time, status, worker_id, _version) " +
            "values(#{id}, #{serialNo}, #{defKey}, #{nodeInfo, jdbcType=BLOB,typeHandler=dev.jianmu.infrastructure.typehandler.NodeInfoTypeHandler}, #{asyncTaskRef}, #{workflowRef}, #{workflowVersion}, #{businessId}, #{triggerId}, #{startTime}, #{endTime}, #{status}, #{workerId}, #{version})")
    void add(TaskInstance taskInstance);

    /**
     * updateStatus
     * @param taskInstance
     */

    @Update("update task_instance set status = #{status}, end_time = #{endTime} where id = #{id}")
    void updateStatus(TaskInstance taskInstance);

    /**
     * updateWorkerId
     * @param taskInstance
     * @return
     */

    @Update("update task_instance set worker_id = #{workerId}, status = 'WAITING', end_time = #{endTime} where id = #{id} and status = 'INIT'")
    boolean updateWorkerId(TaskInstance taskInstance);

    /**
     * acceptTask
     * @param taskInstance
     * @return
     */

    @Update("update task_instance set end_time = #{endTime}, _version = _version + 1 where id = #{id} and _version = #{version}")
    boolean acceptTask(TaskInstance taskInstance);

    /**
     * saveSucceeded
     * @param taskInstance
     */

    @Update("update task_instance set status = #{status}, end_time = #{endTime} where id = #{id}")
    void saveSucceeded(TaskInstance taskInstance);

    /**
     * 根据流程引用删除流程实例
     * @param workflowRef 流程引用
     */
    @Delete("delete from task_instance where workflow_ref = #{workflowRef}")
    void deleteByWorkflowRef(String workflowRef);

    /**
     * 根据触发器ID删除异步任务实例
     * @param triggerId 触发器ID
     */
    @Delete("delete from task_instance where trigger_id = #{triggerId}")
    void deleteByTriggerId(String triggerId);

    /**
     * 根据WorkerID删除卷
     * @param workerId WorkerID
     */
    @Delete("delete from task_instance where worker_id = #{workerId}")
    void deleteByWorkerId(String workerId);

    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from task_instance where id = #{instanceId}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    Optional<TaskInstance> findById(String instanceId);

    /**
     * 根据业务ID查找异步任务实例
     * @param businessId
     * @return
     */

    @Select("select * from task_instance where business_id = #{businessId}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    List<TaskInstance> findByBusinessId(String businessId);

    /**
     * findByBusinessIdAndMaxSerialNo
     * @param businessId
     * @return
     */

    @Select("select * from task_instance where business_id = #{businessId} order by serial_no desc limit 1")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    Optional<TaskInstance> findByBusinessIdAndMaxSerialNo(String businessId);

    /**
     * 根据触发器ID查找任务实例
     * @param triggerId 触发器ID
     * @return 查询结果
     */
    @Select("select * from task_instance where trigger_id = #{triggerId} order by start_time asc")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    List<TaskInstance> findByTriggerId(String triggerId);

    /**
     * 根据WorkerID查找卷
     * @param workerId WorkerID
     * @return 查询结果
     */
    @Select("select * from task_instance where worker_id = #{workerId}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    List<TaskInstance> findByWorkerId(String workerId);

    /**
     * findRunningTask
     * @return
     */

    @Select("select * from task_instance where status = 'RUNNING'")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    List<TaskInstance> findRunningTask();

    /**
     * 查询所有项目
     * @return 查询结果
     */
    @Select("select * from task_instance")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    List<TaskInstance> findAll(
            @Param("pageNum") int pageNum,
            @Param("pageSize") int pageSize
    );

    /**
     * findByWorkerIdAndTriggerIdLimit
     * @param @Param("workerId"
     * @return
     */

    @Select("<script>" +
            "select * from task_instance " +
            "<where> " +
            "worker_id = #{workerId} and status = 'WAITING' And _version = 0 " +
            "<if test='triggerId != null'> AND `trigger_id` = #{triggerId} </if>" +
            "</where>" +
            "limit 1" +
            "</script>")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    Optional<TaskInstance> findByWorkerIdAndTriggerIdLimit(@Param("workerId") String workerId, @Param("triggerId") String triggerId);

    /**
     * findByBusinessIdAndVersion
     * @param @Param("businessId"
     * @return
     */

    @Select("select * from task_instance where business_id = #{businessId} and status = 'WAITING' and _version = #{version}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    Optional<TaskInstance> findByBusinessIdAndVersion(@Param("businessId") String businessId, @Param("version") int version);

    /**
     * findByTriggerIdAndStatus
     * @param @Param("triggerId"
     * @return
     */

    @Select("select * from task_instance where trigger_id = #{triggerId} and status = #{status}")
    @Result(column = "serial_no", property = "serialNo")
    @Result(column = "def_key", property = "defKey")
    @Result(column = "node_info", property = "nodeInfo", typeHandler = NodeInfoTypeHandler.class)
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "workflow_version", property = "workflowVersion")
    @Result(column = "business_id", property = "businessId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "_version", property = "version")
    @Result(column = "start_time", property = "startTime")
    @Result(column = "end_time", property = "endTime")
    List<TaskInstance> findByTriggerIdAndStatus(@Param("triggerId") String triggerId, @Param("status") InstanceStatus status);

    /**
     * findIdAndRefByWorkflowRef
     * @param workflowRef
     * @return
     */

    @Select("select id, async_task_ref from task_instance where workflow_ref = #{workflowRef}")
    @Result(column = "async_task_ref", property = "asyncTaskRef")
    List<TaskInstance> findIdAndRefByWorkflowRef(String workflowRef);
}
