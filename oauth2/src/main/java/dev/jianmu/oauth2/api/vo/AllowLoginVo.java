package dev.jianmu.oauth2.api.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 允许登录配置值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 用于配置OAuth2登录的允许规则，包括允许登录的用户列表和组织列表，
 * 组织可进一步配置允许登录的角色范围。
 *
 * @author Daihw
 * @create 2022/12/6 3:41 下午
 */
@Getter
@Setter
public class AllowLoginVo {
    /**
     * 允许登录的用户名列表
     */
    private List<String> user;
    /**
     * 允许登录的组织列表
     */
    private List<Organization> organization;

    /**
     * 组织配置内部类
     * <p>
     * 定义组织的账户和允许登录的角色范围
     */
    @Getter
    @Setter
    public static class Organization {
        /**
         * 组织账户标识
         */
        @NotBlank(message = "oauth2.git.organization.account配置不能为空")
        private String account;
        /**
         * 允许登录的角色，默认为"all"表示所有角色
         */
        private String role = "all";
    }
}
