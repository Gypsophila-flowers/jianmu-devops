package dev.jianmu.api.mapper;

import dev.jianmu.api.dto.TaskResultDto;
import dev.jianmu.infrastructure.worker.event.TaskFinishedEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 任务结果映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现TaskFinishedEvent事件对象到TaskResultDto的转换。
 * 将任务完成事件中的命令状态码映射为成功标志。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper
public interface TaskResultMapper {
    /** 映射器单例 */
    TaskResultMapper INSTANCE = Mappers.getMapper(TaskResultMapper.class);

    /**
     * 将任务完成事件转换为任务结果DTO
     *
     * @param taskFinishedEvent 任务完成事件
     * @return 任务结果DTO
     */
    @Mapping(target = "taskInstanceId", source = "taskId")
    @Mapping(target = "succeeded", expression = "java(taskFinishedEvent.getCmdStatusCode() == 0)")
    TaskResultDto toTaskResultDto(TaskFinishedEvent taskFinishedEvent);
}
