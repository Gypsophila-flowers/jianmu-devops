package dev.jianmu.infrastructure.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

/**
 * 注册中心 HTTP 客户端
 * <p>
 * 属于 infrastructure 模块 client 子包，通过 RestTemplate 与节点定义注册中心通信。
 * 支持节点定义和版本的查询、同步，使用 HMAC-SHA1 签名认证。
 * </p>
 *
 * @author Ethan Liu
 */
@Slf4j
@Service
public class RegistryClient {
    /** REST 请求模板 */
    private final RestTemplate restTemplate;
    /** 注册中心配置属性 */
    private final RegistryProperties registryProperties;

    /**
     * 构造注册中心客户端
     *
     * @param restTemplate        REST 请求模板
     * @param registryProperties  注册中心配置属性
     */
    public RegistryClient(RestTemplate restTemplate, RegistryProperties registryProperties) {
        this.restTemplate = restTemplate;
        this.registryProperties = registryProperties;
    }

    /**
     * 创建 HTTP 请求头，包含客户端类型、版本和 HMAC-SHA1 签名
     *
     * @param path 请求路径，用于签名计算
     * @return HTTP 请求头
     */
    private HttpHeaders createHeaders(String path) {
        var headers = new HttpHeaders();
        headers.add("X-Client-Type", registryProperties.getType());
        headers.add("X-Client-Version", registryProperties.getVersion());
        if (registryProperties.getAk() == null ||
                registryProperties.getSk() == null ||
                registryProperties.getAk().isBlank() ||
                registryProperties.getSk().isBlank()
        ) {
            return headers;
        }
        try {
            var signature = HmacSha1.encrypt(path, registryProperties.getSk());
            headers.add("X-Access-Key", registryProperties.getAk());
            headers.add("X-Signature", signature);
            return headers;
        } catch (UnsupportedEncodingException | NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("签名失败");
        }
    }

    /**
     * 发送 GET 请求到注册中心
     *
     * @param path   请求路径
     * @param tClass 响应类型
     * @param <T>    响应泛型
     * @return 响应对象
     */
    private <T> T request(String path, Class<T> tClass) {
        var downloadUrl = registryProperties.getUrl() + path;
        var headers = this.createHeaders(path);
        var entity = new HttpEntity<>(headers);
        return this.restTemplate.exchange(downloadUrl, HttpMethod.GET, entity, tClass).getBody();
    }

    /**
     * 根据节点定义引用查找节点定义
     *
     * @param ref 节点定义引用
     * @return 节点定义传输对象
     */
    public Optional<NodeDefinitionDto> findByRef(String ref) {
        try {
            var path = "/hub/download/node_definitions/" + ref;
            var dto = this.request(path, NodeDefinitionDto.class);
            log.info("已下载节点定义: {} 内容为: {}", ref, dto);
            return Optional.ofNullable(dto);
        } catch (HttpClientErrorException | NullPointerException e) {
            log.info("未找到节点定义或节点定义内容不正确: {}", e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * 根据节点定义引用和版本查找节点定义版本
     *
     * @param ref     节点定义引用
     * @param version 版本号
     * @return 节点定义版本传输对象
     */
    public Optional<NodeDefinitionVersionDto> findByRefAndVersion(String ref, String version) {
        try {
            var path = "/hub/download/node_definitions/" + ref + "/versions/" + version;
            var dto = this.request(path, NodeDefinitionVersionDto.class);
            log.info("已下载节点定义版本: {}:{} 内容为: {}", ref, version, dto);
            return Optional.ofNullable(dto);
        } catch (HttpClientErrorException | NullPointerException e) {
            log.info("未找到节点定义版本或节点定义版本内容不正确: {}", e.getMessage());
        }
        return Optional.empty();
    }
}
