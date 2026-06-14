package dev.jianmu.secret.aggregate;

import java.util.List;
import java.util.Optional;

/**
 * 凭证管理器接口。
 * <p>
 * 属于 secret-core 模块，定义了凭证管理的核心操作契约。
 * 提供命名空间和键值对的增删查功能，是凭证存储后端的抽象层，
 * 具体实现可对接不同的密钥存储方案（如本地存储、Vault 等）。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-11-01
 */
public interface CredentialManager {

    /**
     * 获取凭证管理器的类型标识。
     *
     * @return 凭证管理器类型字符串
     */
    String getType();

    /**
     * 创建命名空间。
     *
     * @param namespace 待创建的命名空间对象
     */
    void createNamespace(Namespace namespace);

    /**
     * 删除指定名称的命名空间。
     *
     * @param name 待删除的命名空间名称
     */
    void deleteNamespace(String name);

    /**
     * 创建凭证键值对。
     *
     * @param kvPair 待创建的键值对对象
     */
    void createKVPair(KVPair kvPair);

    /**
     * 删除指定命名空间下的指定键值对。
     *
     * @param namespaceName 命名空间名称
     * @param key           待删除的键名
     */
    void deleteKVPair(String namespaceName, String key);

    /**
     * 根据名称查找命名空间。
     *
     * @param name 命名空间名称
     * @return 查找到的命名空间，若不存在则返回空的 Optional
     */
    Optional<Namespace> findNamespaceByName(String name);

    /**
     * 查找指定命名空间下的所有键值对。
     *
     * @param namespaceName 命名空间名称
     * @return 该命名空间下的所有键值对列表
     */
    List<KVPair> findAllKVByNamespaceName(String namespaceName);

    /**
     * 查找所有命名空间。
     *
     * @return 所有命名空间列表
     */
    List<Namespace> findAllNamespace();

    /**
     * 根据命名空间名称和键名查找指定的键值对。
     *
     * @param namespaceName 命名空间名称
     * @param key           键名
     * @return 查找到的键值对，若不存在则返回空的 Optional
     */
    Optional<KVPair> findByNamespaceNameAndKey(String namespaceName, String key);
}
