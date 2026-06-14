package dev.jianmu.infrastructure.credential;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * 凭证配置属性类
 * <p>
 * 属于 infrastructure 模块 credential 子包，绑定以 "credential" 为前缀的配置项。
 * 配置凭证管理类型和 Vault 连接参数。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Component
@Validated
@ConfigurationProperties(prefix = "credential")
public class CredentialProperties {
    /** 凭证管理类型，如 "local" 或 "vault" */
    @NotBlank
    private String type;
    /** Vault 配置属性，当类型为 vault 时使用 */
    private VaultProperties vault;

    /**
     * Vault 配置属性
     * <p>
     * 配置 HashiCorp Vault 的连接参数和认证方式。
     * </p>
     */
    @Data
    @Component
    @Validated
    public static class VaultProperties {
        /**
         * Vault 认证类型枚举
         */
        public enum AuthenticationType {
            /** Token 认证 */
            TOKEN,
            /** 客户端证书认证 */
            CERT
        }

        /** Vault 服务器地址 */
        @NotNull
        private String url;
        /** Vault KV 引擎名称 */
        private String vaultEngineName;
        /** 认证类型 */
        private AuthenticationType authentication;
        /** Token 认证方式的令牌 */
        private String token;
        /** SSL/TLS 配置 */
        private SslProperties ssl;
        /** 连接超时时间（毫秒），默认 5000 */
        private int connectionTimeout = 5000;
        /** 读取超时时间（毫秒），默认 15000 */
        private int readTimeout = 15000;

        /**
         * SSL/TLS 配置属性
         * <p>
         * 配置 Vault 连接的密钥库和信任库参数。
         * </p>
         */
        @Data
        @Component
        @Validated
        public static class SslProperties {
            /** 密钥库资源 */
            private Resource keyStore;
            /** 密钥库密码 */
            private String keyStorePassword;
            /** 信任库资源 */
            private Resource trustStore;
            /** 信任库密码 */
            private String trustStorePassword;
            /** 密钥库类型 */
            private String keyStoreType;
            /** 信任库类型 */
            private String trustStoreType;
            /** 证书认证路径，默认 "cert" */
            @NotEmpty
            private String certAuthPath = "cert";
        }
    }
}
