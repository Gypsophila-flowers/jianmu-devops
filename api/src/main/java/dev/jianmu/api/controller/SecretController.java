package dev.jianmu.api.controller;

import dev.jianmu.api.dto.KVPairDto;
import dev.jianmu.api.dto.NamespaceDto;
import dev.jianmu.api.mapper.KVPairDtoMapper;
import dev.jianmu.api.mapper.NamespaceDtoMapper;
import dev.jianmu.application.service.SecretApplication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 密钥管理控制器
 * <p>
 * 属于api模块controller包，提供密钥命名空间和键值对的创建与删除功能。
 * 用于管理项目运行所需的敏感信息，如密码、令牌等密钥数据。
 * </p>
 *
 * @author Ethan Liu
 */
@RestController
@RequestMapping("secrets")
@Tag(name = "密钥管理接口", description = "提供密钥创建删除等API")
@SecurityRequirement(name = "bearerAuth")
public class SecretController {
    /** 密钥应用服务 */
    private final SecretApplication secretApplication;

    public SecretController(SecretApplication secretApplication) {
        this.secretApplication = secretApplication;
    }

    /**
     * 创建密钥命名空间
     *
     * @param namespaceDto 命名空间DTO
     */
    @PostMapping("/namespaces")
    @Operation(summary = "创建命名空间", description = "创建命名空间")
    public void createNamespace(@RequestBody @Valid NamespaceDto namespaceDto) {
        var namespace = NamespaceDtoMapper.INSTANCE.toNamespace(namespaceDto);
        this.secretApplication.createNamespace(namespace);
    }

    /**
     * 删除密钥命名空间
     *
     * @param name 命名空间名称
     */
    @DeleteMapping("/namespaces/{name}")
    @Operation(summary = "删除命名空间", description = "删除命名空间")
    public void deleteNamespace(@PathVariable String name) {
        this.secretApplication.deleteNamespace(name);
    }

    /**
     * 在指定命名空间下新增键值对
     *
     * @param name      命名空间名称
     * @param kvPairDto 键值对DTO
     */
    @PostMapping("/namespaces/{name}")
    @Operation(summary = "新增键值对", description = "新增键值对")
    public void createKVPair(@PathVariable String name, @RequestBody @Valid KVPairDto kvPairDto) {
        var kv = KVPairDtoMapper.INSTANCE.toKVPair(kvPairDto);
        kv.setNamespaceName(name);
        this.secretApplication.createKVPair(kv);
    }

    /**
     * 删除指定命名空间下的键值对
     *
     * @param name 命名空间名称
     * @param key  键名
     */
    @DeleteMapping("/namespaces/{name}/{key}")
    @Operation(summary = "删除键值对", description = "删除键值对")
    public void deleteKVPair(@PathVariable String name, @PathVariable String key) {
        this.secretApplication.deleteKVPair(name, key);
    }
}
