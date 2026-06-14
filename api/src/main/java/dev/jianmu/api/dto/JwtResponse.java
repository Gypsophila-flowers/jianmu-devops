package dev.jianmu.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

/**
 * JWT认证响应数据传输对象
 * <p>
 * 属于api模块dto包，用于登录认证成功后返回JWT令牌和用户信息。
 * 包含令牌类型、令牌值、用户ID、用户名、头像URL以及Git仓库信息。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Builder
@Schema(description = "JwtResponse")
public class JwtResponse {
    /** 令牌类型 */
    private String type;
    /** 错误信息 */
    private String message;
    /** JWT令牌 */
    private String token;
    /** 用户ID */
    private String id;
    /** 用户名 */
    private String username;
    /** 头像URL */
    private String avatarUrl;
    /** Git仓库名称 */
    private String gitRepo;
    /** Git仓库所有者 */
    private String gitRepoOwner;
    /** Git仓库ID */
    private String gitRepoId;
    /** 第三方平台类型 */
    private String thirdPartyType;
}
