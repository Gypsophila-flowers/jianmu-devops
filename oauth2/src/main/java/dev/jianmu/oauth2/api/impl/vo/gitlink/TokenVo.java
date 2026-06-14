package dev.jianmu.oauth2.api.impl.vo.gitlink;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * Gitlink平台令牌值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 映射Gitlink平台OAuth2令牌响应的数据结构，包括访问令牌、令牌类型、
 * 过期时间、刷新令牌、权限范围和创建时间。
 *
 * @author huangxi
 * @create 2021-07-05 18:11
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TokenVo {
    /**
     * 访问令牌
     */
    @JsonProperty("access_token")
    private String accessToken;

    /**
     * 令牌类型（如Bearer）
     */
    @JsonProperty("token_type")
    private String tokenType;

    /**
     * 令牌过期时间（秒）
     */
    @JsonProperty("expires_in")
    private long expiresIn;

    /**
     * 刷新令牌，用于获取新的访问令牌
     */
    @JsonProperty("refresh_token")
    private String refreshToken;

    /**
     * 令牌权限范围
     */
    private String scope;

    /**
     * 令牌创建时间（Unix时间戳）
     */
    @JsonProperty("created_at")
    private long createdAt;

}
