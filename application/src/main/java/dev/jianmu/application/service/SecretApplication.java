package dev.jianmu.application.service;

import dev.jianmu.secret.aggregate.CredentialManager;
import dev.jianmu.secret.aggregate.KVPair;
import dev.jianmu.secret.aggregate.Namespace;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 密钥管理应用服务
 * <p>
 * 属于application模块service包，负责密钥命名空间和键值对的增删查功能。
 * 提供命名空间的创建与删除、键值对的创建与删除、以及密钥管理器类型查询等能力。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
public class SecretApplication {
    /** 密钥凭证管理器 */
    private final CredentialManager credentialManager;

    public SecretApplication(CredentialManager credentialManager) {
        this.credentialManager = credentialManager;
    }

    /**
     * 创建密钥命名空间
     *
     * @param namespace 命名空间对象
     */
    public void createNamespace(Namespace namespace) {
        this.credentialManager.createNamespace(namespace);
    }

    /**
     * 删除密钥命名空间
     *
     * @param name 命名空间名称
     */
    public void deleteNamespace(String name) {
        this.credentialManager.deleteNamespace(name);
    }

    /**
     * 创建密钥键值对
     *
     * @param kvPair 键值对对象
     */
    public void createKVPair(KVPair kvPair) {
        this.credentialManager.createKVPair(kvPair);
    }

    /**
     * 删除密钥键值对
     *
     * @param namespaceName 命名空间名称
     * @param key           键名
     */
    public void deleteKVPair(String namespaceName, String key) {
        this.credentialManager.deleteKVPair(namespaceName, key);
    }

    /**
     * 根据名称查找命名空间
     *
     * @param name 命名空间名称
     * @return 包含命名空间的Optional
     */
    public Optional<Namespace> findByName(String name) {
        return this.credentialManager.findNamespaceByName(name);
    }

    /**
     * 根据命名空间名称查找所有键值对
     *
     * @param namespaceName 命名空间名称
     * @return 键值对列表
     */
    public List<KVPair> findAllByNamespaceName(String namespaceName) {
        return this.credentialManager.findAllKVByNamespaceName(namespaceName);
    }

    /**
     * 查找所有命名空间
     *
     * @return 命名空间列表
     */
    public List<Namespace> findAll() {
        return this.credentialManager.findAllNamespace();
    }

    /**
     * 获取密钥管理器类型
     *
     * @return 密钥管理器类型字符串
     */
    public String getCredentialManagerType() {
        return this.credentialManager.getType();
    }
}
