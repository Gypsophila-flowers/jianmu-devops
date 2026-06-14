package dev.jianmu.api.mapper;

import dev.jianmu.api.dto.GitRepoDto;
import dev.jianmu.api.vo.GitRepoVo;
import dev.jianmu.project.aggregate.GitRepo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * Git仓库映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现GitRepoDto与GitRepo领域对象之间的转换，
 * 以及GitRepo到GitRepoVo视图对象的转换。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper
public interface GitRepoMapper {
    /** 映射器单例 */
    GitRepoMapper INSTANCE = Mappers.getMapper(GitRepoMapper.class);

    /**
     * 将Git仓库DTO转换为Git仓库领域对象
     *
     * @param gitRepoDto Git仓库DTO
     * @return Git仓库领域对象
     */
    GitRepo toGitRepo(GitRepoDto gitRepoDto);

    /**
     * 将Git仓库DTO转换为Git仓库领域对象（忽略ID字段）
     *
     * @param gitRepoDto Git仓库DTO
     * @return Git仓库领域对象（不含ID）
     */
    @Mapping(target = "id", source = "id", ignore = true)
    GitRepo toGitRepoWithoutId(GitRepoDto gitRepoDto);

    /**
     * 将Git仓库领域对象转换为Git仓库视图对象
     *
     * @param gitRepo Git仓库领域对象
     * @return Git仓库视图对象
     */
    GitRepoVo toGitRepoVo(GitRepo gitRepo);
}
