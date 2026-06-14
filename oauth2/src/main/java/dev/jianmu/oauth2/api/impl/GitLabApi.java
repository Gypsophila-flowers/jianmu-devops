package dev.jianmu.oauth2.api.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.oauth2.api.OAuth2Api;
import dev.jianmu.oauth2.api.config.OAuth2Properties;
import dev.jianmu.oauth2.api.exception.*;
import dev.jianmu.oauth2.api.impl.dto.gitlab.LoggingDto;
import dev.jianmu.oauth2.api.impl.vo.gitlab.OrgMemberVo;
import dev.jianmu.oauth2.api.impl.vo.gitlab.TokenVo;
import dev.jianmu.oauth2.api.impl.vo.gitlab.UserInfoVo;
import dev.jianmu.oauth2.api.vo.IBranchesVo;
import dev.jianmu.oauth2.api.vo.IRepoMemberVo;
import dev.jianmu.oauth2.api.vo.IRepoVo;
import dev.jianmu.oauth2.api.vo.IUserInfoVo;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ServerErrorException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * GitLab平台OAuth2 API实现类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现OAuth2Api接口，封装与GitLab平台的OAuth2认证交互逻辑，
 * 包括获取授权地址、获取访问令牌、获取用户信息以及检查组织成员等功能。
 * 仓库相关接口（getRepo、getRepoMembers、getBranches）暂未实现。
 *
 * @author huangxi
 * @create 2022-08-10 14:32
 */
@Component
public class GitLabApi implements OAuth2Api {
    /**
     * JSON对象映射器，配置忽略未知属性
     */
    private final static ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper();
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * HTTP请求模板，用于调用GitLab平台API
     */
    private final RestTemplate restTemplate;
    /**
     * OAuth2配置属性，包含GitLab平台的连接配置
     */
    private final OAuth2Properties oAuth2Properties;

    /**
     * 构造函数，注入RestTemplate和OAuth2配置属性
     *
     * @param restTemplate      HTTP请求模板
     * @param oAuth2Properties  OAuth2配置属性
     */
    public GitLabApi(RestTemplate restTemplate, OAuth2Properties oAuth2Properties) {
        this.restTemplate = restTemplate;
        this.oAuth2Properties = oAuth2Properties;
    }

    /**
     * 获取GitLab平台的OAuth2授权地址
     *
     * @param redirectUri 回调地址，授权成功后重定向的URI
     * @return GitLab授权页面的完整URL
     */
    @Override
    public String getAuthUrl(String redirectUri) {
        redirectUri = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
        String clientId = URLEncoder.encode(this.oAuth2Properties.getGitlab().getClientId(), StandardCharsets.UTF_8);
        String responseType = URLEncoder.encode(this.oAuth2Properties.getGitlab().getResponseType(), StandardCharsets.UTF_8);
        String scope = URLEncoder.encode(this.oAuth2Properties.getGitlab().getScope(), StandardCharsets.UTF_8);
        return this.oAuth2Properties.getGitlab().getCodeUrl() + "?" +
                "client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&response_type=" + responseType +
                "&scope=" + scope;
    }

    /**
     * 通过授权码获取GitLab平台的访问令牌
     *
     * @param code        OAuth2授权码
     * @param redirectUri 回调地址，需与获取授权码时一致
     * @return 访问令牌字符串
     * @throws GetTokenRequestParameterErrorException 请求参数错误时抛出
     * @throws HttpServerException                     服务器端错误时抛出
     * @throws JsonParseException                      JSON解析失败时抛出
     */
    @Override
    public String getAccessToken(String code, String redirectUri) {
        // 封装请求条件
        LoggingDto gitlabLoggingDto = LoggingDto.builder()
                .clientId(this.oAuth2Properties.getGitlab().getClientId())
                .clientSecret(this.oAuth2Properties.getGitlab().getClientSecret())
                .code(code)
                .grantType(this.oAuth2Properties.getGitlab().getGrantType())
                .redirectUri(redirectUri)
                .build();

        String gitlabLoginJson;
        try {
            gitlabLoginJson = MAPPER.writeValueAsString(gitlabLoggingDto);
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(gitlabLoginJson, headers);

        // 发送请求, 获取token
        ResponseEntity<String> tokenEntity;
        try {
            tokenEntity = this.restTemplate.exchange(this.oAuth2Properties.getGitlab().getTokenUrl(), HttpMethod.POST, entity, String.class);
        } catch (HttpClientErrorException e) {
            throw new GetTokenRequestParameterErrorException(e.getMessage());
        } catch (ServerErrorException e) {
            throw new HttpServerException(e.getMessage());
        }

        TokenVo gitlabTokenVo;
        try {
            gitlabTokenVo = MAPPER.readValue(tokenEntity.getBody(), TokenVo.class);
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }
        return gitlabTokenVo.getAccessToken();
    }

    /**
     * 通过访问令牌获取GitLab平台用户信息
     *
     * @param accessToken OAuth2访问令牌
     * @return GitLab用户信息值对象
     * @throws AccessTokenDoesNotExistException 访问令牌无效或不存在时抛出
     * @throws HttpServerException              服务器端错误时抛出
     * @throws JsonParseException               JSON解析失败时抛出
     */
    @Override
    public IUserInfoVo getUserInfo(String accessToken) {
        String userTokenInfoUrl = this.oAuth2Properties.getGitlab().getApiUrl() + "user?access_token=" + accessToken;
        ResponseEntity<String> userInfoEntity;
        try {
            userInfoEntity = this.restTemplate.exchange(
                    userTokenInfoUrl,
                    HttpMethod.GET,
                    null,
                    String.class);
        } catch (HttpClientErrorException e) {
            throw new AccessTokenDoesNotExistException(e.getMessage());
        } catch (ServerErrorException e) {
            throw new HttpServerException(e.getMessage());
        }

        String userInfo = userInfoEntity.getBody();
        UserInfoVo gitlabUserInfoVo;
        try {
            gitlabUserInfoVo = MAPPER.readValue(userInfo, UserInfoVo.class);
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }

        return gitlabUserInfoVo;
    }

    /**
     * 获取GitLab平台仓库详细信息（暂未实现）
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return 始终返回null
     */
    @Override
    public IRepoVo getRepo(String accessToken, String gitRepo, String gitRepoOwner) {
        return null;
    }

    /**
     * 获取GitLab平台仓库成员列表（暂未实现）
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return 始终返回null
     */
    @Override
    public List<? extends IRepoMemberVo> getRepoMembers(String accessToken, String gitRepo, String gitRepoOwner) {
        return null;
    }

    /**
     * 获取GitLab平台仓库所有分支（暂未实现）
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return 始终返回null
     */
    @Override
    public IBranchesVo getBranches(String accessToken, String gitRepo, String gitRepoOwner) {
        return null;
    }

    /**
     * 创建带有Bearer认证的HTTP请求头
     *
     * @param token OAuth2访问令牌
     * @return 包含Authorization头的HttpHeaders对象
     */
    private HttpHeaders createHeader(String token) {
        var httpHeaders = new HttpHeaders();
        httpHeaders.add(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        return httpHeaders;
    }

    /**
     * 检查用户是否为GitLab平台指定组织的成员
     * <p>
     * 通过查询GitLab组内成员信息，验证用户的访问级别是否达到配置的最低要求
     *
     * @param accessToken OAuth2访问令牌
     * @param org         组织标识（GitLab组路径）
     * @param userId      用户ID
     * @param username    用户名（GitLab平台未使用）
     * @return 如果用户是组织成员且访问级别满足要求则返回true，否则返回false
     * @throws NoPermissionException  无权限时抛出
     * @throws HttpClientException    客户端请求错误时抛出
     * @throws HttpServerException    服务器端错误时抛出
     * @throws JsonParseException     JSON解析失败时抛出
     */
    @Override
    public boolean checkOrganizationMember(String accessToken, String org, String userId, String username) {
        var url = this.oAuth2Properties.getGitlab().getApiUrl() + "groups/{org}/members/{userId}";
        var pathParam = Map.of("org", org, "userId", userId);
        var requestEntity = new HttpEntity<>(this.createHeader(accessToken));
        try {
            var entity = this.restTemplate.exchange(url, HttpMethod.GET, requestEntity, String.class, pathParam);
            try {
                var vo = MAPPER.readValue(entity.getBody(), OrgMemberVo.class);
                return this.oAuth2Properties.getGitlab().findAccessLevel(org) <= vo.getAccessLevel();
            } catch (JsonProcessingException e) {
                throw new JsonParseException(e.getMessage());
            }
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return false;
            }
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED) ||
                    e.getStatusCode().equals(HttpStatus.FORBIDDEN)) {
                throw new NoPermissionException(e.getMessage());
            }
            throw new HttpClientException(e.getMessage());
        } catch (HttpServerException e) {
            throw new HttpServerException(e.getMessage());
        }
    }
}

