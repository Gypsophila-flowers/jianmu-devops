package dev.jianmu.api.jwt;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;

/**
 * 禁用安全配置类
 * <p>
 * 属于api模块jwt包，当配置项jianmu.auth-mode=false时激活。
 * 完全禁用Spring Security认证，所有请求均无需认证即可访问。
 * </p>
 *
 * @author Ethan Liu
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@ConditionalOnProperty(prefix = "jianmu", name = "auth-mode", havingValue = "false")
public class DisableSecurityConfig {

    /**
     * 返回null的认证提供者，禁用认证
     *
     * @return null
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        return null;
    }

    /**
     * 配置Web安全，忽略所有请求的认证检查
     *
     * @return Web安全定制器
     */
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().anyRequest();
    }

}
