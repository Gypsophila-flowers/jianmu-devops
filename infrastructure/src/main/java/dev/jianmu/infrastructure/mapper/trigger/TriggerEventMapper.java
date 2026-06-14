package dev.jianmu.infrastructure.mapper.trigger;

import dev.jianmu.trigger.event.TriggerEvent;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;

import java.util.Optional;

/**
 * 触发器事件 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.trigger 子包，提供触发器事件表的数据库操作。
 * 支持事件的增删查，删除时级联删除关联的 Web 请求记录。
 * </p>
 *
 * @author Ethan Liu
 */
public interface TriggerEventMapper {
    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("SELECT * FROM `jianmu_trigger_event` WHERE id = #{id}")
    @Result(column = "project_id", property = "projectId")
    @Result(column = "trigger_id", property = "triggerId")
    @Result(column = "web_request_id", property = "webRequestId")
    @Result(column = "trigger_type", property = "triggerType")
    @Result(column = "occurred_time", property = "occurredTime")
    Optional<TriggerEvent> findById(String id);

    /**
     * 新增
     * @return
     */

    @Insert("insert into jianmu_trigger_event(id, project_id, trigger_id, web_request_id, trigger_type, occurred_time) " +
            "values(#{id}, #{projectId}, #{triggerId}, #{webRequestId}, #{triggerType}, #{occurredTime})")
    void save(TriggerEvent triggerEvent);

    /**
     * unknown
     * @param utf8mb4_0900_ai_ci
     * @return
     */

    @Delete("delete t1, t2 from jianmu_trigger_event t1 " +
            "left join jianmu_web_request t2 on t1.web_request_id = (t2.id collate utf8mb4_0900_ai_ci) " +
            "where t1.id = #{triggerId}")
    void deleteByTriggerId(String triggerId);

    /**
     * unknown
     * @param utf8mb4_0900_ai_ci
     * @return
     */

    @Delete("delete t1, t2 from jianmu_trigger_event t1 " +
            "left join jianmu_web_request t2 on t1.web_request_id = (t2.id collate utf8mb4_0900_ai_ci) " +
            "where t1.project_id = #{projectId}")
    void deleteByProjectId(String projectId);
}
