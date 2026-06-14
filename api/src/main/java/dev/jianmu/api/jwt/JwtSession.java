package dev.jianmu.api.jwt;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JWT会话信息
 * <p>
 * 属于api模块jwt包，封装JWT令牌中存储的用户会话信息。
 * 包含用户ID、用户名、昵称、头像URL以及Git仓库权限和仓库信息。
 * 作为JWT Subject的JSON序列化对象使用。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JwtSession {
    /**
     * Git仓库角色枚举
     */
    public enum Role {
        OWNER,
        ADMIN,
        MEMBER
    }

    /** 用户ID */
    private String id;
    /** 头像URL */
    private String avatarUrl;
    /** 昵称 */
    private String nickname;
    /** 用户名 */
    private String username;
    /** Git仓库ID */
    private String gitRepoId;
    /** Git仓库名称 */
    private String gitRepo;
    /** Git仓库所有者 */
    private String gitRepoOwner;

    /** Git仓库角色 */
    private Role gitRepoRole;



}
