package dev.jianmu.oauth2.api.config;

import dev.jianmu.oauth2.api.exception.RoleNotExistedException;
import dev.jianmu.oauth2.api.vo.AllowLoginVo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * GitLab平台配置属性类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 封装GitLab平台的OAuth2连接配置，包括客户端凭证、API地址、
 * 授权类型、权限范围和允许登录规则等。设置allowLogin时会校验角色配置的合法性，
 * 并提供根据组织查找最低访问级别的方法。
 *
 * @author huangxi
 * @create 2021-08-10 15:08
 */
@Setter
@Getter
@Component
public class GitLabConfigProperties {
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
        var roles = Arrays.stream(GitLabConfigProperties.Role.values()).map(Enum::name)
                .collect(Collectors.toList());
        var noneMatch = allowLogin.getOrganization().stream()
                .noneMatch(t -> roles.contains(t.getRole()));
        if (noneMatch) {
            throw new RoleNotExistedException("oauth2.gitlab.allowLogin.organization.role 配置错误，可选值：" + roles);
        }
    }

    /**
     * 根据组织标识查找允许登录的最低访问级别
     *
     * @param org 组织标识（GitLab组路径）
     * @return 最低访问级别对应的数值
     */
    public Integer findAccessLevel(String org) {
        var organization = this.getAllowLogin().getOrganization().stream()
                .filter(t -> t.getAccount().equals(org))
                .findFirst()
                .orElseThrow();
        return GitLabConfigProperties.Role.valueOf(organization.getRole()).accessLevel;
    }

    /**
     * GitLab平台组织角色枚举
     * <p>
     * 定义GitLab平台允许登录的组织角色范围及其对应的访问级别
     */
    public enum Role {
        /**
         * 所有角色（最低访问级别10）
         */
        all(10),
        /**
         * 访客角色（访问级别10）
         */
        Guest(10),
        /**
         * 报告者角色（访问级别20）
         */
        Reporter(20),
        /**
         * 开发者角色（访问级别30）
         */
        Developer(30),
        /**
         * 维护者角色（访问级别40）
         */
        Maintainer(40),
        /**
         * 所有者角色（访问级别50）
         */
        Owner(50);

        /**
         * 访问级别数值
         */
        private final Integer accessLevel;

        /**
         * 枚举构造函数
         *
         * @param accessLevel 访问级别数值
         */
        Role(Integer accessLevel) {
            this.accessLevel = accessLevel;
        }
    }
}
