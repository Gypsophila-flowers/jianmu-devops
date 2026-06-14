package dev.jianmu.api.mapper;

import dev.jianmu.api.dto.ProjectGroupDto;
import dev.jianmu.project.aggregate.ProjectGroup;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 项目组DTO映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现ProjectGroupDto到ProjectGroup领域对象的转换。
 * </p>
 *
 * @author Daihw
 */
@Mapper
public interface ProjectGroupDtoMapper {
    /** 映射器单例 */
    ProjectGroupDtoMapper INSTANCE = Mappers.getMapper(ProjectGroupDtoMapper.class);

    /**
     * 将项目组DTO转换为项目组领域对象
     *
     * @param projectGroupDto 项目组DTO
     * @return 项目组领域对象
     */
    ProjectGroup toProjectGroup(ProjectGroupDto projectGroupDto);
}
