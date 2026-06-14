package dev.jianmu.infrastructure.mapper.task;

import dev.jianmu.task.aggregate.Volume;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 卷 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.task 子包，提供卷表的数据库操作。
 * 支持卷的创建、查询、激活、污点标记和清理等操作。
 * </p>
 *
 * @author <a href="https://gitee.com/ethan-liu">Ethan Liu</a>
 */
public interface VolumeMapper {

    /**
     * 新增
     * @return
     */

    @Insert("insert into volume(id, name, scope, workflow_ref, worker_id, available, taint, cleaning, created_time, available_time) " +
            "values(#{id}, #{name}, #{scope}, #{workflowRef}, #{workerId}, #{available}, #{taint}, #{cleaning}, #{createdTime}, #{availableTime})")
    void create(Volume volume);

    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from volume where id = #{id}")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "available_time", property = "availableTime")
    Optional<Volume> findById(String id);

    /**
     * findByNameAndWorkflowRef
     * @param @Param("name"
     * @return
     */

    @Select("select * from volume where name = #{name} and workflow_ref = #{workflowRef}")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "available_time", property = "availableTime")
    Optional<Volume> findByNameAndWorkflowRef(@Param("name") String name, @Param("workflowRef") String workflowRef);

    /**
     * 根据流程引用查找项目
     * @param workflowRef 流程引用
     * @return 查询结果
     */
    @Select("select * from volume where workflow_ref = #{workflowRef}")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "available_time", property = "availableTime")
    List<Volume> findByWorkflowRef(String workflowRef);

    /**
     * findByWorkflowRefAndScope
     * @param @Param("workflowRef"
     * @return
     */

    @Select("select * from volume where workflow_ref = #{workflowRef} and scope = #{scope}")
    @Result(column = "workflow_ref", property = "workflowRef")
    @Result(column = "worker_id", property = "workerId")
    @Result(column = "created_time", property = "createdTime")
    @Result(column = "available_time", property = "availableTime")
    List<Volume> findByWorkflowRefAndScope(@Param("workflowRef") String workflowRef, @Param("scope") Volume.Scope scope);

    /**
     * activate
     * @param volume
     */

    @Update("update volume set available = #{available}, cleaning = #{cleaning}, worker_id = #{workerId}, available_time = #{availableTime} where id = #{id}")
    void activate(Volume volume);

    /**
     * taint
     * @param volume
     */

    @Update("update volume set taint = #{taint} where id = #{id}")
    void taint(Volume volume);

    /**
     * clean
     * @param volume
     */

    @Update("update volume set cleaning = #{cleaning}, available = #{available} where id = #{id}")
    void clean(Volume volume);

    /**
     * 根据ID删除Worker
     * @param id WorkerID
     */
    @Delete("delete from volume where id = #{id}")
    void deleteById(String id);

    /**
     * deleteByNameAndWorkflowRef
     * @param @Param("name"
     */

    @Delete("delete from volume where name = #{name} and workflow_ref = #{workflowRef}")
    void deleteByNameAndWorkflowRef(@Param("name") String name, @Param("workflowRef") String workflowRef);
}
