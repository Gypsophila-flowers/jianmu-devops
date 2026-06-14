package dev.jianmu.oauth2.api.impl.vo.gitea;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * Gitea平台令牌值对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 映射Gitea平台OAuth2令牌响应的数据结构，包括访问令牌、令牌类型、
 * 过期时间和刷新令牌。
 *
 * @author huangxi
 * @create 2022-08-24 15:01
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
}
