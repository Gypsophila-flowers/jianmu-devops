package dev.jianmu.oauth2.api.config;

import dev.jianmu.oauth2.api.exception.RoleNotExistedException;
import dev.jianmu.oauth2.api.vo.AllowLoginVo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gitee平台配置属性类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 封装Gitee平台的OAuth2连接配置，包括客户端凭证、API地址、
 * 授权类型、权限范围和允许登录规则等。设置allowLogin时会校验角色配置的合法性，
 * 并提供根据组织查找允许角色列表的方法。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Setter
@Getter
@Component
public class GiteeConfigProperties {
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
     * 授权码获取URL
     */
    private String codeUrl;
    /**
     * 响应类型（如code）
     */
    private String responseType;
    /**
     * API基础地址
     */
    private String apiUrl;
    /**
     * 授权类型（如authorization_code）
     */
    private String grantType;
    /**
     * OAuth2权限范围
     */
    private String scope;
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
        var roles = Arrays.stream(Role.values()).map(Enum::name)
                .collect(Collectors.toList());
        var noneMatch = allowLogin.getOrganization().stream()
                .noneMatch(t -> roles.contains(t.getRole()));
        if (noneMatch) {
            throw new RoleNotExistedException("oauth2.gitee.allowLogin.organization.role 配置错误，可选值：" + roles);
        }
    }

    /**
     * 根据组织标识查找允许登录的角色列表
     *
     * @param org 组织标识
     * @return 允许登录的角色名称列表
     */
    public List<String> findRoles(String org) {
        var organization = this.getAllowLogin().getOrganization().stream()
                .filter(t -> t.getAccount().equals(org))
                .findFirst()
                .orElseThrow();
        return Role.valueOf(organization.getRole()).roles;
    }

    /**
     * Gitee平台组织角色枚举
     * <p>
     * 定义Gitee平台允许登录的组织角色范围及其对应的允许角色列表
     */
    public enum Role {
        /**
         * 所有角色（允许admin和member）
         */
        all(List.of("admin", "member")),
        /**
         * 仅管理员角色（仅允许admin）
         */
        admin(List.of("admin")),
        /**
         * 成员角色（允许admin和member）
         */
        member(List.of("admin", "member"));

        /**
         * 允许的角色名称列表
         */
        private final List<String> roles;

        /**
         * 枚举构造函数
         *
         * @param roles 允许的角色名称列表
         */
        Role(List<String> roles) {
            this.roles = roles;
        }
    }
}
