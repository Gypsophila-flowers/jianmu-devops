package dev.jianmu.oauth2.api.config;

import dev.jianmu.oauth2.api.exception.RoleNotExistedException;
import dev.jianmu.oauth2.api.vo.AllowLoginVo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Gitlink平台配置属性类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 封装Gitlink平台的OAuth2连接配置，包括客户端凭证、API地址、
 * 授权类型和允许登录规则等。设置allowLogin时会校验角色配置的合法性。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Setter
@Getter
@Component
public class GitlinkConfigProperties {
    /**
     * 客户端密钥
     */
    private String clientSecret;
    /**
     * 客户端ID
     */
    private String clientId;
    /**
     * 令牌获取URL
     */
    private String tokenUrl;
    /**
     * API基础地址
     */
    private String apiUrl;
    /**
     * 授权类型（如authorization_code）
     */
    private String grantType;
    /**
     * 平台基础URL
     */
    private String baseUrl;
    /**
     * 平台用户名（用于API认证）
     */
    private String username;
    /**
     * 平台密码（用于API认证）
     */
    private String password;
    /**
     * 响应类型（如code）
     */
    private String responseType;
    /**
     * 允许登录配置
     */
    private AllowLoginVo allowLogin;

    /**
     * 设置允许登录配置，同时校验组织角色是否合法
     *
     * @param allowLogin 允许登录配置值对象
     * @throws RoleNotExistedException 角色配置不在有效范围内时抛出
     */
    public void setAllowLogin(AllowLoginVo allowLogin) {
        this.allowLogin = allowLogin;
        if (allowLogin.getOrganization() == null) {
            return;
        }
        var roles = Arrays.stream(GiteeConfigProperties.Role.values()).map(Enum::name)
                .collect(Collectors.toList());
        var noneMatch = allowLogin.getOrganization().stream()
                .noneMatch(t -> roles.contains(t.getRole()));
        if (noneMatch) {
            throw new RoleNotExistedException("oauth2.gitlink.allowLogin.organization.role 配置错误，可选值：" + roles);
        }
    }

    /**
     * Gitlink平台组织角色枚举
     * <p>
     * 定义Gitlink平台允许登录的组织角色范围
     */
    public enum Role {
        /**
         * 所有角色
         */
        all,
        /**
         * 管理员角色
         */
        admin,
        /**
         * 开发者角色
         */
        developer
    }
}
