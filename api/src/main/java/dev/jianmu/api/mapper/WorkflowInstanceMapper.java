package dev.jianmu.api.mapper;

import dev.jianmu.api.vo.WorkflowInstanceVo;
import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import dev.jianmu.workflow.aggregate.process.TaskStatus;
import dev.jianmu.workflow.aggregate.process.WorkflowInstance;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 流程实例映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现WorkflowInstance领域对象到WorkflowInstanceVo视图对象的转换。
 * 支持单个对象和列表的转换。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper(imports = {AsyncTaskInstance.class, TaskStatus.class})
public interface WorkflowInstanceMapper {
    /** 映射器单例 */
    WorkflowInstanceMapper INSTANCE = Mappers.getMapper(WorkflowInstanceMapper.class);

    /**
     * 将WorkflowInstance领域对象转换为WorkflowInstanceVo视图对象
     *
     * @param workflowInstance 流程实例领域对象
     * @return 流程实例视图对象
     */
    WorkflowInstanceVo toWorkflowInstanceVo(WorkflowInstance workflowInstance);

    /**
     * 将WorkflowInstance列表转换为WorkflowInstanceVo列表
     *
     * @param workflowInstanceList 流程实例领域对象列表
     * @return 流程实例视图对象列表
     */
    List<WorkflowInstanceVo> toWorkflowInstanceVoList(List<WorkflowInstance> workflowInstanceList);
}
