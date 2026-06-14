package dev.jianmu.api.mapper;

import dev.jianmu.api.vo.ProjectDetailVo;
import dev.jianmu.api.vo.ProjectVo;
import dev.jianmu.project.aggregate.Project;
import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import org.mapstruct.factory.Mappers;

/**
 * 项目映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现Project领域对象到ProjectVo和ProjectDetailVo视图对象的转换。
 * 包含DSL来源枚举的映射和字段名称的映射。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper(imports = {AsyncTaskInstance.class})
public interface ProjectMapper {
    /** 映射器单例 */
    ProjectMapper INSTANCE = Mappers.getMapper(ProjectMapper.class);

    /**
     * 将Project领域对象转换为ProjectVo视图对象
     *
     * @param project 项目领域对象
     * @return 项目视图对象
     */
    @Mapping(target = "source", source = "dslSource")
    @Mapping(target = "name", source = "workflowName")
    @Mapping(target = "description", source = "workflowDescription")
    @Mapping(target = "status", expression = "java(\"INIT\")")
    ProjectVo toProjectVo(Project project);

    /**
     * 将DSL来源枚举转换为前端展示来源枚举
     *
     * @param dslSource DSL来源枚举
     * @return 前端展示来源枚举
     */
    @ValueMapping(source = "GIT", target = "GIT")
    @ValueMapping(source = "LOCAL", target = "LOCAL")
    @ValueMapping(source = MappingConstants.NULL, target = "LOCAL")
    ProjectVo.Source enumConverter(Project.DslSource dslSource);

    /**
     * 将Project领域对象转换为ProjectDetailVo详情视图对象
     *
     * @param project 项目领域对象
     * @return 项目详情视图对象
     */
    ProjectDetailVo toProjectDetailVo(Project project);
}
