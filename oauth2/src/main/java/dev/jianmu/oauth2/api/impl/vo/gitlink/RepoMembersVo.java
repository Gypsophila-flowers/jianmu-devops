package dev.jianmu.oauth2.api.impl.vo.gitlink;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jianmu.oauth2.api.vo.IRepoMemberVo;
import lombok.*;

import java.util.List;

/**
 * Gitlink平台仓库成员值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 映射Gitlink平台返回的仓库协作者列表数据结构，
 * 包含成员总数和成员详情列表。
 *
 * @author huangxi
 * @create 2022-07-06 18:03
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RepoMembersVo {
    /**
     * 成员总数
     */
    @JsonProperty("total_count")
    private int totalCount;
    /**
     * 成员详情列表
     */
    private List<MemberVo> members;
    /**
     * 响应状态码
     */
    private Integer status;
    /**
     * 响应消息
     */
    private String message;

    /**
     * Gitlink仓库成员详情内部类
     * <p>
     * 实现IRepoMemberVo接口，映射单个仓库成员的信息
     */
    @Setter
    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MemberVo implements IRepoMemberVo {
        /**
         * 成员ID
         */
        private int id;
        /**
         * 成员名称
         */
        private String name;
        /**
         * 成员登录名
         */
        private String login;
        /**
         * 成员头像URL
         */
        @JsonProperty("image_url")
        private String imageUrl;
        /**
         * 成员邮箱
         */
        private String email;
        /**
         * 是否为仓库所有者
         */
        @JsonProperty("is_owner")
        private boolean isOwner;
        /**
         * 成员角色标识
         */
        private String role;
        /**
         * 成员角色名称
         */
        @JsonProperty("role_name")
        private String roleName;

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
         * 判断成员是否为仓库管理员
         *
         * @return 如果角色为Manager则返回true，否则返回false
         */
        @Override
        public boolean isAdmin() {
            return this.role.equals("Manager");
        }
    }
}
