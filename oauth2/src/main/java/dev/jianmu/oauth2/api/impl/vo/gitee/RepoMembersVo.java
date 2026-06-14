package dev.jianmu.oauth2.api.impl.vo.gitee;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import dev.jianmu.oauth2.api.vo.IRepoMemberVo;
import lombok.*;

/**
 * Gitee平台仓库成员值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现IRepoMemberVo接口，映射Gitee平台返回的仓库协作者数据结构，
 * 包括成员登录名、仓库所有者和权限信息。
 *
 * @author huangxi
 * @create 2022-07-07 15:40
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RepoMembersVo implements IRepoMemberVo {
    /**
     * 成员登录名
     */
    private String login;
    /**
     * 仓库所有者名称
     */
    private String owner;
    /**
     * 成员权限信息
     */
    private Permissions permissions;

    /**
     * 获取成员用户名
     *
     * @return 成员登录名
     */
    @Override
    public String getUsername() {
        return this.login;
    }

    /**
     * 判断成员是否为仓库所有者
     *
     * @return 如果成员登录名与仓库所有者相同则返回true，否则返回false
     */
    @Override
    public boolean isOwner() {
        return this.login.equals(this.owner);
    }

    /**
     * 判断成员是否为仓库管理员
     *
     * @return 如果成员拥有admin权限则返回true，否则返回false
     */
    @Override
    public boolean isAdmin() {
        return this.permissions.isAdmin();
    }

    /**
     * 权限信息内部类
     * <p>
     * 表示Gitee平台仓库成员的权限详情
     */
    @Setter
    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Permissions {
        /**
         * 是否拥有管理员权限
         */
        private boolean admin;
    }
}
