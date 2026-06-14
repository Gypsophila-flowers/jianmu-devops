package dev.jianmu.oauth2.api.impl.dto.gitee;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Gitee平台OAuth2登录请求数据传输对象
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 封装Gitee平台OAuth2获取访问令牌时所需的请求参数，
 * 包括授权类型、授权码、客户端ID、回调地址和客户端密钥。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Builder
@Getter
@Setter
public class LoggingDto {
    /**
     * 授权类型（如authorization_code）
     */
    @JsonProperty("grant_type")
    private String grantType;

    /**
     * OAuth2授权码
     */
    private String code;

    /**
     * 客户端ID
     */
    @JsonProperty("client_id")
    private String clientId;

    /**
     * 回调地址，需与获取授权码时一致
     */
    @JsonProperty("redirect_uri")
    private String redirectUri;

    /**
     * 客户端密钥
     */
    @JsonProperty("client_secret")
    private String clientSecret;
}
