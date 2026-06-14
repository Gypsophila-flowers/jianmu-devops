package dev.jianmu.infrastructure.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * JWT 配置属性类
 * <p>
 * 属于 infrastructure 模块 jwt 子包，绑定以 "jianmu.api" 为前缀的配置项。
 * 配置 JWT 令牌的密钥、过期时间和管理员账号信息，提供密码加密和校验功能。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Component
@ConfigurationProperties(prefix = "jianmu.api")
public class JwtProperties {
    /** 密码编码器，用于管理员密码的 BCrypt 加密 */
    private PasswordEncoder passwordEncoder;
    /** JWT 令牌签名密钥 */
    private String jwtSecret;
    /** JWT 令牌过期时间（毫秒） */
    private int jwtExpirationMs;
    /** 管理员用户名，默认 admin */
    private String adminUser = "admin";
    /** 管理员密码，若未配置则使用默认密码 */
    private String adminPasswd;

    /**
     * 构造 JWT 配置属性，初始化 BCrypt 密码编码器
     */
    public JwtProperties() {
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * 检查管理员密码是否已配置
     *
     * @return 若管理员密码非空则返回 true
     */
    public boolean checkAdminPassword() {
        return StringUtils.hasLength(this.adminPasswd);
    }

    /**
     * 获取管理员密码，若已配置则返回配置的密码，否则返回传入的密码
     *
     * @param password 默认密码
     * @return 实际使用的密码
     */
    public String getPassword(String password) {
        if (this.checkAdminPassword()) {
            return this.adminPasswd;
        }
        return password;
    }

    /**
     * 获取加密后的密码
     *
     * @param password 待加密的原始密码
     * @return BCrypt 加密后的密码字符串
     */
    public String getEncryptedPassword(String password) {
        return this.passwordEncoder.encode(this.getPassword(password));
    }
}
