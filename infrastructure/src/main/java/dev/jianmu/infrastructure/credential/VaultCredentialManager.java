package dev.jianmu.infrastructure.credential;

import dev.jianmu.secret.aggregate.CredentialManager;
import dev.jianmu.secret.aggregate.KVPair;
import dev.jianmu.secret.aggregate.Namespace;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.vault.core.VaultKeyValueOperationsSupport;
import org.springframework.vault.core.VaultOperations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Vault 凭证管理器
 * <p>
 * 属于 infrastructure 模块 credential 子包，基于 HashiCorp Vault 实现凭证管理。
 * 当凭证类型配置为 "vault" 时生效，通过 Vault API 管理密钥命名空间和键值对。
 * </p>
 *
 * @author Ethan Liu
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "credential", name = "type", havingValue = "vault")
public class VaultCredentialManager implements CredentialManager {
    /** Vault 操作模板 */
    private final VaultOperations vaultOperations;
    /** 凭证配置属性 */
    private final CredentialProperties credentialProperties;

    /** Vault 内置示例键名，用于保持命名空间非空 */
    private final static String EXAMPLE_KEY = "JIANMU_EXAMPLE_KEY";
    /** Vault 内置示例键值 */
    private final static String EXAMPLE_VALUE = "JIANMU_EXAMPLE_VALUE";

    /**
     * 构造 Vault 凭证管理器
     *
     * @param vaultOperations       Vault 操作模板
     * @param credentialProperties  凭证配置属性
     */
    public VaultCredentialManager(VaultOperations vaultOperations, CredentialProperties credentialProperties) {
        this.vaultOperations = vaultOperations;
        this.credentialProperties = credentialProperties;
    }

    /**
     * 获取凭证管理器类型
     *
     * @return "vault"
     */
    @Override
    public String getType() {
        return "vault";
    }

    /**
     * 创建命名空间，在 Vault 中写入示例键值对以标记命名空间存在
     *
     * @param namespace 命名空间对象
     * @throws RuntimeException 命名空间已存在时抛出
     */
    @Override
    public void createNamespace(Namespace namespace) {
        var res = this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .get(namespace.getName());
        if (res != null && res.getData() != null) {
            throw new RuntimeException("该命名空间已存在");
        }
        var map = Map.of(EXAMPLE_KEY, EXAMPLE_VALUE);
        this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .put(namespace.getName(), map);
    }

    /**
     * 删除命名空间，从 Vault 中删除对应的键值路径
     *
     * @param name 命名空间名称
     */
    @Override
    public void deleteNamespace(String name) {
        this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .delete(name);
    }

    /**
     * 创建键值对，校验键名非内置键名、命名空间存在且键名不重复
     *
     * @param kvPair 键值对对象
     * @throws RuntimeException 键名为内置键名、命名空间不存在或键名已存在时抛出
     */
    @Override
    public void createKVPair(KVPair kvPair) {
        if (kvPair.getKey().equals(EXAMPLE_KEY)) {
            throw new RuntimeException("该密钥名称为内置密钥名称，不可添加");
        }
        var res = this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .get(kvPair.getNamespaceName());
        if (res == null || res.getData() == null) {
            throw new RuntimeException("未找到对应的命名空间");
        }
        if (res.getData().get(kvPair.getKey()) != null) {
            throw new RuntimeException("秘钥名称在该命名空间下已存在");
        }
        res.getData().put(kvPair.getKey(), kvPair.getValue());
        this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .put(kvPair.getNamespaceName(), res.getData());
    }

    /**
     * 删除键值对，删除后若命名空间为空则写入示例键值对以保持非空
     *
     * @param namespaceName 命名空间名称
     * @param key           键名
     * @throws RuntimeException 键名为内置键名或命名空间不存在时抛出
     */
    @Override
    public void deleteKVPair(String namespaceName, String key) {
        if (key.equals(EXAMPLE_KEY)) {
            throw new RuntimeException("该密钥名称为内置密钥名称，不可删除");
        }
        var res = this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .get(namespaceName);
        if (res == null || res.getData() == null) {
            throw new RuntimeException("未找到对应的命名空间");
        }
        res.getData().remove(key);
        if (res.getData().isEmpty()) {
            res.getData().put(EXAMPLE_KEY, EXAMPLE_VALUE);
        }
        this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .put(namespaceName, res.getData());
    }

    /**
     * 根据名称查找命名空间
     *
     * @param name 命名空间名称
     * @return 命名空间对象，不存在则返回空
     */
    @Override
    public Optional<Namespace> findNamespaceByName(String name) {
        var res = this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .get(name);
        if (res == null) {
            return Optional.empty();
        }
        return Optional.of(Namespace.Builder.aNamespace().name(name).build());
    }

    /**
     * 查找指定命名空间下的所有键值对，过滤内置示例键
     *
     * @param namespaceName 命名空间名称
     * @return 键值对列表
     */
    @Override
    public List<KVPair> findAllKVByNamespaceName(String namespaceName) {
        List<KVPair> kvPairs = new ArrayList<>();
        var res = this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                .get(namespaceName);
        if (res != null && res.getData() != null) {
            kvPairs = res.getData().entrySet().stream()
                    .filter(entry -> !entry.getKey().equals(EXAMPLE_KEY))
                    .map(entry -> KVPair.Builder.aKVPair().namespaceName(namespaceName).key(entry.getKey()).value(entry.getValue().toString()).build())
                    .collect(Collectors.toList());
        }
        return kvPairs;
    }

    /**
     * 查找所有命名空间
     *
     * @return 命名空间列表
     */
    @Override
    public List<Namespace> findAllNamespace() {
        var list = vaultOperations.list(this.credentialProperties.getVault().getVaultEngineName());
        if (list == null) {
            return List.of();
        }
        return list.stream()
                .map(name -> Namespace.Builder.aNamespace().name(name).build())
                .collect(Collectors.toList());
    }

    /**
     * 根据命名空间名称和键名查找键值对，过滤内置示例键
     *
     * @param namespaceName 命名空间名称
     * @param key           键名
     * @return 键值对对象
     */
    @Override
    public Optional<KVPair> findByNamespaceNameAndKey(String namespaceName, String key) {
        List<KVPair> kvPairs = new ArrayList<>();
        try {
            var res = this.vaultOperations.opsForKeyValue(this.credentialProperties.getVault().getVaultEngineName(), VaultKeyValueOperationsSupport.KeyValueBackend.KV_1)
                    .get(namespaceName);
            if (res != null && res.getData() != null) {
                return res.getData().entrySet().stream()
                        .filter(entry -> entry.getKey().equals(key) && !entry.getKey().equals(EXAMPLE_KEY))
                        .map(entry -> KVPair.Builder.aKVPair().namespaceName(namespaceName).key(entry.getKey()).value(entry.getValue().toString()).build())
                        .findFirst();
            }
        } catch (Exception e) {
            log.warn("vault exception: {}", e.getMessage());
        }
        return Optional.empty();
    }
}
