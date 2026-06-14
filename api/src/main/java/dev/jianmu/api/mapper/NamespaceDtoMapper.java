package dev.jianmu.api.mapper;

import dev.jianmu.api.dto.NamespaceDto;
import dev.jianmu.secret.aggregate.Namespace;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 命名空间DTO映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现NamespaceDto到Namespace领域对象的转换。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper
public interface NamespaceDtoMapper {
    /** 映射器单例 */
    NamespaceDtoMapper INSTANCE = Mappers.getMapper(NamespaceDtoMapper.class);

    /**
     * 将命名空间DTO转换为命名空间领域对象
     *
     * @param namespaceDto 命名空间DTO
     * @return 命名空间领域对象
     */
    Namespace toNamespace(NamespaceDto namespaceDto);
}
