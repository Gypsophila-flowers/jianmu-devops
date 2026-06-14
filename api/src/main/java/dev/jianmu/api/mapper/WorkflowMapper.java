package dev.jianmu.api.mapper;

import dev.jianmu.api.vo.WorkflowVo;
import dev.jianmu.workflow.aggregate.definition.Workflow;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 流程定义映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现Workflow领域对象到WorkflowVo视图对象的转换。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper
public interface WorkflowMapper {
    /** 映射器单例 */
    WorkflowMapper INSTANCE = Mappers.getMapper(WorkflowMapper.class);

    /**
     * 将Workflow领域对象转换为WorkflowVo视图对象
     *
     * @param workflow 流程定义领域对象
     * @return 流程定义视图对象
     */
    WorkflowVo toWorkflowVo(Workflow workflow);
}
