package dev.jianmu.api.mapper;

import dev.jianmu.api.vo.TaskInstanceVo;
import dev.jianmu.task.aggregate.InstanceStatus;
import dev.jianmu.task.aggregate.TaskInstance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ValueMapping;
import org.mapstruct.ValueMappings;
import org.mapstruct.factory.Mappers;

/**
 * 任务实例映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现TaskInstance领域对象到TaskInstanceVo视图对象的转换。
 * 包含实例状态枚举的映射，将内部状态转换为前端展示状态。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper
public interface TaskInstanceMapper {
    /** 映射器单例 */
    TaskInstanceMapper INSTANCE = Mappers.getMapper(TaskInstanceMapper.class);

    /**
     * 将TaskInstance领域对象转换为TaskInstanceVo视图对象
     *
     * @param taskInstance 任务实例领域对象
     * @return 任务实例视图对象
     */
    @Mapping(target = "instanceId", source = "id")
    @Mapping(target = "nodeName", source = "asyncTaskRef")
    TaskInstanceVo toTaskInstanceVo(TaskInstance taskInstance);

    /**
     * 将内部实例状态枚举转换为前端展示状态枚举
     *
     * @param instanceStatus 内部实例状态
     * @return 前端展示状态
     */
    @ValueMappings({
            @ValueMapping(target = "WAITING", source = "WAITING"),
            @ValueMapping(target = "RUNNING", source = "RUNNING"),
            @ValueMapping(target = "FAILED", source = "EXECUTION_FAILED"),
            @ValueMapping(target = "FAILED", source = "DISPATCH_FAILED"),
            @ValueMapping(target = "SUCCEEDED", source = "EXECUTION_SUCCEEDED")
    })
    TaskInstanceVo.Status toTaskInstanceStatus(InstanceStatus instanceStatus);
}
