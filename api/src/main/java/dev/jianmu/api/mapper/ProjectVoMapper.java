package dev.jianmu.api.mapper;

import dev.jianmu.project.query.ProjectVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 项目视图对象映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现查询层ProjectVo到api层ProjectVo的转换。
 * 包含DSL来源、工作流名称和描述字段的映射。
 * </p>
 *
 * @author Daihw
 */
@Mapper
public interface ProjectVoMapper {
    /** 映射器单例 */
    ProjectVoMapper INSTANCE = Mappers.getMapper(ProjectVoMapper.class);

    /**
     * 将查询层项目视图对象转换为API层项目视图对象
     *
     * @param projectVo 查询层项目视图对象
     * @return API层项目视图对象
     */
    @Mapping(target = "source", source = "dslSource")
    @Mapping(target = "name", source = "workflowName")
    @Mapping(target = "description", source = "workflowDescription")
    @Mapping(target = "status", expression = "java(\"INIT\")")
    dev.jianmu.api.vo.ProjectVo toProjectVo(ProjectVo projectVo);
}
