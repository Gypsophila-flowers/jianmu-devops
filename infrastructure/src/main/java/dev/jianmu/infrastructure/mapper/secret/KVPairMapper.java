package dev.jianmu.infrastructure.mapper.secret;

import dev.jianmu.secret.aggregate.KVPair;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 键值对 Mapper 接口
 * <p>
 * 属于 infrastructure 模块 mapper.secret 子包，提供密钥键值对表的数据库操作。
 * 支持键值对的增删查，支持按命名空间筛选。
 * </p>
 *
 * @author Ethan Liu
 */
public interface KVPairMapper {
    /**
     * 新增
     * @return
     */

    @Insert("insert into secret_kv_pair(namespace_name, kv_key, kv_value) " +
            "values(#{namespaceName}, #{key}, #{value})")
    void add(KVPair kvPair);

    /**
     * deleteByNameAndKey
     * @param @Param("namespaceName"
     */

    @Delete("delete from secret_kv_pair where namespace_name = #{namespaceName} and kv_key = #{key}")
    void deleteByNameAndKey(@Param("namespaceName") String namespaceName, @Param("key") String key);

    /**
     * 根据命名空间名称删除键值对
     * @param namespaceName 命名空间名称
     */
    @Delete("delete from secret_kv_pair where namespace_name = #{namespaceName}")
    void deleteByName(@Param("namespaceName") String namespaceName);

    /**
     * 根据命名空间名称和键名查找键值对
     * @param @Param("namespaceName"
     * @return
     */

    @Select("select * from secret_kv_pair where namespace_name = #{namespaceName} and kv_key = #{key}")
    @Result(column = "namespace_name", property = "namespaceName")
    @Result(column = "kv_key", property = "key")
    @Result(column = "kv_value", property = "value")
    Optional<KVPair> findByNamespaceNameAndKey(@Param("namespaceName") String namespaceName, @Param("key") String key);

    /**
     * 根据命名空间名称查找键值对
     * @param namespaceName 命名空间名称
     * @return 查询结果
     */
    @Select("select * from secret_kv_pair where namespace_name = #{namespaceName}")
    @Result(column = "namespace_name", property = "namespaceName")
    @Result(column = "kv_key", property = "key")
    @Result(column = "kv_value", property = "value")
    List<KVPair> findByNamespaceName(@Param("namespaceName") String namespaceName);
}
