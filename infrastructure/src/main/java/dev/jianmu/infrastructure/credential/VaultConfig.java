package dev.jianmu.infrastructure.credential;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.util.StringUtils;
import org.springframework.vault.authentication.ClientAuthentication;
import org.springframework.vault.authentication.ClientCertificateAuthentication;
import org.springframework.vault.authentication.ClientCertificateAuthenticationOptions;
import org.springframework.vault.authentication.TokenAuthentication;
import org.springframework.vault.client.ClientHttpRequestFactoryFactory;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.config.AbstractVaultConfiguration;
import org.springframework.vault.support.ClientOptions;
import org.springframework.vault.support.SslConfiguration;
import org.springframework.vault.support.SslConfiguration.KeyStoreConfiguration;

import java.net.URI;
import java.time.Duration;

/**
 * Vault 配置类
 * <p>
 * 属于 infrastructure 模块 credential 子包，当凭证类型配置为 "vault" 时生效。
 * 配置 HashiCorp Vault 连接参数和认证方式，支持 Token 和客户端证书两种认证模式。
 * </p>
 *
 * @author Ethan Liu
 */
@Configuration
@ConditionalOnProperty(prefix = "credential", name = "type", havingValue = "vault")
public class VaultConfig extends AbstractVaultConfiguration {
    /** 凭证配置属性 */
    private final CredentialProperties credentialProperties;

    /**
     * 构造 Vault 配置
     *
     * @param credentialProperties 凭证配置属性
     */
    public VaultConfig(CredentialProperties credentialProperties) {
        this.credentialProperties = credentialProperties;
    }

    /**
     * 根据 SSL 配置属性创建 SSL 配置对象
     *
     * @param ssl SSL 配置属性
     * @return SSL 配置对象
     */
    static SslConfiguration createSslConfiguration(CredentialProperties.VaultProperties.SslProperties ssl) {
        if (ssl == null) {
            return SslConfiguration.unconfigured();
        }
        KeyStoreConfiguration keyStore = KeyStoreConfiguration.unconfigured();
        KeyStoreConfiguration trustStore = KeyStoreConfiguration.unconfigured();
        if (ssl.getKeyStore() != null) {
            if (StringUtils.hasText(ssl.getKeyStorePassword())) {
                keyStore = KeyStoreConfiguration.of(ssl.getKeyStore(), ssl.getKeyStorePassword().toCharArray());
            } else {
                keyStore = KeyStoreConfiguration.of(ssl.getKeyStore());
            }

            if (StringUtils.hasText(ssl.getKeyStoreType())) {
                keyStore = keyStore.withStoreType(ssl.getKeyStoreType());
            }
        }
        if (ssl.getTrustStore() != null) {

            if (StringUtils.hasText(ssl.getTrustStorePassword())) {
                trustStore = KeyStoreConfiguration.of(ssl.getTrustStore(), ssl.getTrustStorePassword().toCharArray());
            } else {
                trustStore = KeyStoreConfiguration.of(ssl.getTrustStore());
            }

            if (StringUtils.hasText(ssl.getTrustStoreType())) {
                trustStore = trustStore.withStoreType(ssl.getTrustStoreType());
            }
        }

        return new SslConfiguration(keyStore, trustStore);
    }

    /**
     * 创建 HTTP 请求工厂，配置连接超时和 SSL
     *
     * @return 客户端 HTTP 请求工厂
     */
    private ClientHttpRequestFactory clientHttpRequestFactory() {
        var clientOptions = new ClientOptions(Duration.ofMillis(this.credentialProperties.getVault().getConnectionTimeout()),
                Duration.ofMillis(this.credentialProperties.getVault().getReadTimeout()));

        var sslConfiguration = VaultConfig.createSslConfiguration(this.credentialProperties.getVault().getSsl());
        return ClientHttpRequestFactoryFactory.create(clientOptions, sslConfiguration);
    }

    /**
     * 获取客户端请求工厂包装器
     *
     * @return 客户端请求工厂包装器
     */
    @Override
    public ClientFactoryWrapper clientHttpRequestFactoryWrapper() {
        return new ClientFactoryWrapper(this.clientHttpRequestFactory());
    }

    /**
     * 获取 Vault 端点地址
     *
     * @return Vault 端点对象
     */
    @Override
    public VaultEndpoint vaultEndpoint() {
        return VaultEndpoint.from(URI.create(this.credentialProperties.getVault().getUrl()));
    }

    /**
     * 获取客户端认证方式，支持 Token 和客户端证书两种模式
     *
     * @return 客户端认证对象
     */
    @Override
    public ClientAuthentication clientAuthentication() {
        if (this.credentialProperties.getVault().getAuthentication() == CredentialProperties.VaultProperties.AuthenticationType.CERT) {
            var options = ClientCertificateAuthenticationOptions.builder()
                    .path(this.credentialProperties.getVault().getSsl().getCertAuthPath())
                    .build();
            return new ClientCertificateAuthentication(options, restOperations());
        } else {
            return new TokenAuthentication(this.credentialProperties.getVault().getToken());
        }
    }
}
