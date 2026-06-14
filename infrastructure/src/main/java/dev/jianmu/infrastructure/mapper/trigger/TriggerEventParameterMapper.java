package dev.jianmu.infrastructure.mapper.trigger;

import dev.jianmu.trigger.event.TriggerEventParameter;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 触发器事件参数 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.trigger 子包，提供触发器事件参数表的数据库操作。
 * 支持参数的增删查，支持按触发器ID批量删除和查询。
 * </p>
 *
 * @author Ethan Liu
 */
public interface TriggerEventParameterMapper {
    /**
     * 根据ID查找项目
     * @param id 项目ID
     * @return 查询结果
     */
    @Select("SELECT * FROM `jianmu_trigger_event_parameter` WHERE trigger_event_id = #{triggerEventId}")
    @Result(column = "parameter_id", property = "parameterId")
    List<TriggerEventParameter> findById(String triggerEventId);

    /**
     * 新增
     * @return
     */

    @Insert("insert into jianmu_trigger_event_parameter(trigger_event_id, name, type, value, parameter_id) " +
        "values(#{triggerEventId}, #{ep.name}, #{ep.type}, #{ep.value}, #{ep.parameterId})")
    void save(@Param("triggerEventId") String triggerEventId, @Param("ep") TriggerEventParameter triggerEventParameter);

    /**
     * unknown
     * @param utf8mb4_0900_ai_ci
     * @return
     */

    @Delete("delete t1, t2 from jianmu_trigger_event_parameter t1 " +
        "left join parameter t2 on t1.parameter_id = (t2.id collate utf8mb4_0900_ai_ci) " +
        "where t1.trigger_event_id = #{triggerId}")
    void deleteByTriggerId(String triggerId);

    /**
     * unknown
     * @param separator='
     * @param close='
     * @return
     */

    @Delete("<script>" +
        "delete from jianmu_trigger_event_parameter " +
        "where `trigger_event_id` IN <foreach collection='triggerIds' item='item' open='(' separator=',' close=')'> #{item}</foreach>" +
        "</script>")
    void deleteParameterByTriggerIdIn(@Param("triggerIds") List<String> triggerIds);

    /**
     * unknown
     * @param separator='
     * @param close='
     * @return
     */

    @Select("<script>" +
        "select parameter_id from jianmu_trigger_event_parameter " +
        "where `trigger_event_id` IN <foreach collection='triggerIds' item='item' open='(' separator=',' close=')'> #{item}</foreach>" +
        "</script>")
    List<String> findParameterIdByTriggerIdIn(@Param("triggerIds") List<String> triggerIds);
}
