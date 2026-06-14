package dev.jianmu.infrastructure.credential;

import dev.jianmu.infrastructure.mapper.secret.KVPairMapper;
import dev.jianmu.infrastructure.mapper.secret.NamespaceMapper;
import dev.jianmu.secret.aggregate.CredentialManager;
import dev.jianmu.secret.aggregate.KVPair;
import dev.jianmu.secret.aggregate.Namespace;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 本地凭证管理器
 * <p>
 * 属于 infrastructure 模块 credential 子包，基于数据库实现凭证管理。
 * 当凭证类型配置为 "local" 时生效（默认），通过 MyBatis Mapper 管理密钥命名空间和键值对。
 * </p>
 *
 * @author Ethan Liu
 */
@Component
@ConditionalOnProperty(prefix = "credential", name = "type", havingValue = "local", matchIfMissing = true)
public class LocalCredentialManager implements CredentialManager {
    /** 命名空间 Mapper */
    private final NamespaceMapper namespaceMapper;
    /** 键值对 Mapper */
    private final KVPairMapper kvPairMapper;

    /**
     * 构造本地凭证管理器
     *
     * @param namespaceMapper 命名空间 Mapper
     * @param kvPairMapper    键值对 Mapper
     */
    public LocalCredentialManager(NamespaceMapper namespaceMapper, KVPairMapper kvPairMapper) {
        this.namespaceMapper = namespaceMapper;
        this.kvPairMapper = kvPairMapper;
    }

    /**
     * 获取凭证管理器类型
     *
     * @return "local"
     */
    @Override
    public String getType() {
        return "local";
    }

    /**
     * 创建命名空间，设置最后修改时间后持久化
     *
     * @param namespace 命名空间对象
     */
    @Override
    public void createNamespace(Namespace namespace) {
        namespace.setLastModifiedTime();
        this.namespaceMapper.add(namespace);
    }

    /**
     * 删除命名空间及其下所有键值对
     *
     * @param name 命名空间名称
     */
    @Override
    public void deleteNamespace(String name) {
        this.namespaceMapper.delete(name);
        this.kvPairMapper.deleteByName(name);
    }

    /**
     * 创建键值对，校验命名空间存在且键名不重复
     *
     * @param kvPair 键值对对象
     * @throws RuntimeException 命名空间不存在或键名已存在时抛出
     */
    @Override
    public void createKVPair(KVPair kvPair) {
        var namespace = this.namespaceMapper.findByName(kvPair.getNamespaceName())
                .orElseThrow(() -> new RuntimeException("未找到对应的命名空间"));
        namespace.setLastModifiedTime();

        var existedKvPair = this.kvPairMapper.findByNamespaceNameAndKey(kvPair.getNamespaceName(), kvPair.getKey());
        if (existedKvPair.isPresent()) {
            throw new RuntimeException("秘钥名称在该命名空间下已存在");
        }

        this.namespaceMapper.updateLastModifiedTime(namespace);
        this.kvPairMapper.add(kvPair);
    }

    /**
     * 删除键值对，同时更新命名空间的最后修改时间
     *
     * @param namespaceName 命名空间名称
     * @param key           键名
     */
    @Override
    public void deleteKVPair(String namespaceName, String key) {
        var namespace = this.namespaceMapper.findByName(namespaceName)
                .orElseThrow(() -> new RuntimeException("未找到对应的命名空间"));
        namespace.setLastModifiedTime();
        this.namespaceMapper.updateLastModifiedTime(namespace);
        this.kvPairMapper.deleteByNameAndKey(namespaceName, key);
    }

    /**
     * 根据名称查找命名空间
     *
     * @param name 命名空间名称
     * @return 命名空间对象
     */
    @Override
    public Optional<Namespace> findNamespaceByName(String name) {
        return this.namespaceMapper.findByName(name);
    }

    /**
     * 查找指定命名空间下的所有键值对
     *
     * @param namespaceName 命名空间名称
     * @return 键值对列表
     */
    @Override
    public List<KVPair> findAllKVByNamespaceName(String namespaceName) {
        return this.kvPairMapper.findByNamespaceName(namespaceName);
    }

    /**
     * 查找所有命名空间
     *
     * @return 命名空间列表
     */
    @Override
    public List<Namespace> findAllNamespace() {
        return this.namespaceMapper.findAll();
    }

    /**
     * 根据命名空间名称和键名查找键值对
     *
     * @param namespaceName 命名空间名称
     * @param key           键名
     * @return 键值对对象
     */
    @Override
    public Optional<KVPair> findByNamespaceNameAndKey(String namespaceName, String key) {
        return this.kvPairMapper.findByNamespaceNameAndKey(namespaceName, key);
    }
}
