package dev.jianmu.infrastructure.client;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 节点定义注册中心配置属性类
 * <p>
 * 属于 infrastructure 模块 client 子包，绑定以 "registry" 为前缀的配置项。
 * 配置注册中心的版本、类型、URL 和认证信息。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Component
@ConfigurationProperties(prefix = "registry")
public class RegistryProperties {
    private String version;
    private String type;
    private String url;
    private String ak;
    private String sk;
}
