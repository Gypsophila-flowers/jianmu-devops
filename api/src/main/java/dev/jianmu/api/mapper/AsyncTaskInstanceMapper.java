package dev.jianmu.api.mapper;

import dev.jianmu.api.vo.AsyncTaskInstanceVo;
import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 异步任务实例映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现AsyncTaskInstance领域对象到AsyncTaskInstanceVo视图对象的转换。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper
public interface AsyncTaskInstanceMapper {
    /** 映射器单例 */
    AsyncTaskInstanceMapper INSTANCE = Mappers.getMapper(AsyncTaskInstanceMapper.class);

    /**
     * 将异步任务实例领域对象转换为异步任务实例视图对象
     *
     * @param asyncTaskInstance 异步任务实例领域对象
     * @return 异步任务实例视图对象
     */
    AsyncTaskInstanceVo toAsyncTaskInstanceVo(AsyncTaskInstance asyncTaskInstance);
}
