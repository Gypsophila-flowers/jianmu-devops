package dev.jianmu.api.mapper;

import dev.jianmu.api.dto.KVPairDto;
import dev.jianmu.secret.aggregate.KVPair;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 键值对DTO映射器
 * <p>
 * 属于api模块mapper包，使用MapStruct实现KVPairDto到KVPair领域对象的转换。
 * </p>
 *
 * @author Ethan Liu
 */
@Mapper
public interface KVPairDtoMapper {
    /** 映射器单例 */
    KVPairDtoMapper INSTANCE = Mappers.getMapper(KVPairDtoMapper.class);

    /**
     * 将键值对DTO转换为键值对领域对象
     *
     * @param kvPairDto 键值对DTO
     * @return 键值对领域对象
     */
    KVPair toKVPair(KVPairDto kvPairDto);
}
