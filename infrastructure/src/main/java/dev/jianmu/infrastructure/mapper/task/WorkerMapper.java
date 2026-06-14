package dev.jianmu.infrastructure.mapper.task;

import dev.jianmu.worker.aggregate.Worker;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Worker Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.task 子包，提供 Worker 表的数据库操作。
 * 支持 Worker 的增删改查，支持按类型和标签筛选。
 * </p>
 *
 * @author Ethan Liu
 */
public interface WorkerMapper {
    /**
     * 新增
     * @return
     */

    @Insert("insert into worker(id, name, tags, capacity, os, arch, status, type, created_time) " +
            "values(#{id}, #{name}, #{tags}, #{capacity}, #{os}, #{arch}, #{status}, #{type}, #{createdTime})")
    void add(Worker worker);

    /**
     * 根据名称删除命名空间
     * @param name 命名空间名称
     */
    @Delete("delete from worker where id = #{id}")
    void delete(Worker worker);

    /**
     * updateStatus
     * @param worker
     */

    @Update("update worker set status = #{status} where id = #{id}")
    void updateStatus(Worker worker);

    /**
     * updateInfo
     * @param worker
     */

    @Update("update worker set name = #{name}, tags = #{tags}, capacity = #{capacity}, os = #{os}, arch = #{arch} where id = #{id}")
    void updateInfo(Worker worker);

    /**
     * 查询所有项目
     * @return 查询结果
     */
    @Select("select * from worker")
    @Result(column = "created_time", property = "createdTime")
    List<Worker> findAll();

    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("select * from worker where id = #{workerId}")
    @Result(column = "created_time", property = "createdTime")
    Optional<Worker> findById(String workerId);

    /**
     * unknown
     * @param close='
     * @return
     */

    @Select("<script> " +
            "select * from worker" +
            "<where>" +
            " type IN " +
            " <foreach collection='types' item='item' open='(' close=')' separator=','> #{item} " +
            " </foreach>" +
            "</where>" +
            "</script>")
    @Result(column = "created_time", property = "createdTime")
    List<Worker> findByTypeInAndCreatedTimeLessThan(@Param("types") List<Worker.Type> types, @Param("createdTime") LocalDateTime createdTime);

    /**
     * unknown
     * @param close='
     * @return
     */

    @Select("<script> " +
            "select * from worker" +
            "<where>" +
            " type IN " +
            " <foreach collection='types' item='item' open='(' close=')' separator=','> #{item} " +
            " </foreach>" +
            " and " +
            " tags IN " +
            " <foreach collection='tags' item='tag' open='(' close=')' separator=','> #{tag} " +
            " </foreach>" +
            "</where>" +
            "</script>")
    @Result(column = "created_time", property = "createdTime")
    List<Worker> findByTypeInAndTagAndCreatedTimeLessThan(@Param("types") List<Worker.Type> types, @Param("tags") List<String> tags, @Param("createdTime") LocalDateTime createdTime);

}
