package dev.jianmu.infrastructure.mapper.trigger;

import dev.jianmu.infrastructure.typehandler.WebhookTypeHandler;
import dev.jianmu.trigger.aggregate.Trigger;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 触发器 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.trigger 子包，提供触发器表的数据库操作。
 * 支持触发器的增删改查，使用 WebhookTypeHandler 处理 Webhook 字段序列化。
 * </p>
 *
 * @author Ethan Liu
 */
public interface TriggerMapper {
    /**
     * 新增
     * @param jdbcType=BLOB
     * @param typeHandler=dev.jianmu.infrastructure.typehandler.WebhookTypeHandler}
     * @return
     */

    @Insert("insert into jianmu_trigger(id, project_id, type, schedule, webhook) " +
            "values(#{id}, #{projectId}, #{type}, #{schedule}, #{webhook, jdbcType=BLOB, typeHandler=dev.jianmu.infrastructure.typehandler.WebhookTypeHandler})")
    void add(Trigger trigger);

    /**
     * updateById
     * @param trigger
     */

    @Update("update jianmu_trigger set project_id = #{projectId}, type = #{type}, schedule = #{schedule}, webhook = #{webhook, jdbcType=BLOB, typeHandler=dev.jianmu.infrastructure.typehandler.WebhookTypeHandler} where id = #{id}")
    void updateById(Trigger trigger);

    /**
     * 根据ID删除Worker
     * @param id WorkerID
     */
    @Delete("delete from jianmu_trigger where id = #{id}")
    void deleteById(String id);

    /**
     * 根据项目ID查找关联
     * @param projectId 项目ID
     * @return 查询结果
     */
    @Select("SELECT * FROM `jianmu_trigger` WHERE project_id = #{projectId}")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "webhook", property = "webhook", typeHandler = WebhookTypeHandler.class)
    Optional<Trigger> findByProjectId(String projectId);

    /**
     * 根据触发器ID查找任务实例
     * @param triggerId 触发器ID
     * @return 查询结果
     */
    @Select("SELECT * FROM `jianmu_trigger` WHERE id = #{triggerId}")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "webhook", property = "webhook", typeHandler = WebhookTypeHandler.class)
    Optional<Trigger> findByTriggerId(String triggerId);

    /**
     * findAllByType
     * @param type
     * @return
     */

    @Select("SELECT * FROM `jianmu_trigger` WHERE type = #{type}")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "webhook", property = "webhook", typeHandler = WebhookTypeHandler.class)
    List<Trigger> findAllByType(Trigger.Type type);
}
