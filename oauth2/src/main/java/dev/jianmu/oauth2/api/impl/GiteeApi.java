package dev.jianmu.oauth2.api.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.oauth2.api.OAuth2Api;
import dev.jianmu.oauth2.api.config.OAuth2Properties;
import dev.jianmu.oauth2.api.exception.*;
import dev.jianmu.oauth2.api.impl.dto.gitee.LoggingDto;
import dev.jianmu.oauth2.api.impl.vo.gitee.*;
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
 * Gitee平台OAuth2 API实现类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现OAuth2Api接口，封装与Gitee平台的OAuth2认证交互逻辑，
 * 包括获取授权地址、获取访问令牌、获取用户信息、获取仓库信息、
 * 获取仓库成员列表、获取分支列表以及检查组织成员等功能。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Component
public class GiteeApi implements OAuth2Api {
    /**
     * JSON对象映射器
     */
    private final static ObjectMapper MAPPER = new ObjectMapper();
    /**
     * HTTP请求模板，用于调用Gitee平台API
     */
    private final RestTemplate restTemplate;
    /**
     * OAuth2配置属性，包含Gitee平台的连接配置
     */
    private final OAuth2Properties oAuth2Properties;

    /**
     * 构造函数，注入RestTemplate和OAuth2配置属性
     *
     * @param restTemplate      HTTP请求模板
     * @param oAuth2Properties  OAuth2配置属性
     */
    public GiteeApi(RestTemplate restTemplate, OAuth2Properties oAuth2Properties) {
        this.restTemplate = restTemplate;
        this.oAuth2Properties = oAuth2Properties;
    }

    /**
     * 获取Gitee平台的OAuth2授权地址
     *
     * @param redirectUri 回调地址，授权成功后重定向的URI
     * @return Gitee授权页面的完整URL
     */
    @Override
    public String getAuthUrl(String redirectUri) {
        redirectUri = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
        String clientId = URLEncoder.encode(this.oAuth2Properties.getGitee().getClientId(), StandardCharsets.UTF_8);
        String responseType = URLEncoder.encode(this.oAuth2Properties.getGitee().getResponseType(), StandardCharsets.UTF_8);
        String scope = URLEncoder.encode(this.oAuth2Properties.getGitee().getScope(), StandardCharsets.UTF_8);
        return this.oAuth2Properties.getGitee().getCodeUrl() + "?" +
                "client_id=" + clientId +
                "&redirect_uri=" + redirectUri +
                "&response_type=" + responseType +
                "&scope=" + scope;
    }

    /**
     * 通过授权码获取Gitee平台的访问令牌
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
        LoggingDto giteeLoginVo = LoggingDto.builder()
                .clientId(this.oAuth2Properties.getGitee().getClientId())
                .clientSecret(this.oAuth2Properties.getGitee().getClientSecret())
                .code(code)
                .grantType(this.oAuth2Properties.getGitee().getGrantType())
                .redirectUri(redirectUri)
                .build();


        String giteeLoginJson;
        try {
            giteeLoginJson = MAPPER.writeValueAsString(giteeLoginVo);
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(giteeLoginJson, headers);

        // 发送请求, 获取token
        ResponseEntity<String> tokenEntity;
        try {
            tokenEntity = this.restTemplate.exchange(this.oAuth2Properties.getGitee().getTokenUrl(), HttpMethod.POST, entity, String.class);
        } catch (HttpClientErrorException e) {
            throw new GetTokenRequestParameterErrorException(e.getMessage());
        } catch (ServerErrorException e) {
            throw new HttpServerException(e.getMessage());
        }

        TokenVo giteeTokenVo;
        try {
            giteeTokenVo = MAPPER.readValue(tokenEntity.getBody(), TokenVo.class);
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }
        return giteeTokenVo.getAccessToken();
    }

    /**
     * 通过访问令牌获取Gitee平台用户信息
     *
     * @param accessToken OAuth2访问令牌
     * @return Gitee用户信息值对象
     * @throws AccessTokenDoesNotExistException 访问令牌无效或不存在时抛出
     * @throws HttpServerException              服务器端错误时抛出
     * @throws JsonParseException               JSON解析失败时抛出
     */
    @Override
    public IUserInfoVo getUserInfo(String accessToken) {
        String userTokenInfoUrl = this.oAuth2Properties.getGitee().getApiUrl() + "user?access_token=" + accessToken;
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
        UserInfoVo giteeUserInfoVo;
        try {
            giteeUserInfoVo = MAPPER.readValue(userInfo, UserInfoVo.class);
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }

        return giteeUserInfoVo;
    }

    /**
     * 获取Gitee平台仓库详细信息
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return Gitee仓库信息值对象
     * @throws NoPermissionException  无权限访问仓库时抛出
     * @throws HttpClientException    客户端请求错误时抛出
     * @throws HttpServerException    服务器端错误时抛出
     * @throws JsonParseException     JSON解析失败时抛出
     */
    @Override
    public IRepoVo getRepo(String accessToken, String gitRepo, String gitRepoOwner) {
        String repoUrl = this.oAuth2Properties.getGitee().getApiUrl() + "repos/" +
                gitRepoOwner + "/" + gitRepo + "?access_token=" + accessToken;
        ResponseEntity<String> entity;
        try {
            entity = this.restTemplate.exchange(
                    repoUrl,
                    HttpMethod.GET,
                    null,
                    String.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED) ||
                    e.getStatusCode().equals(HttpStatus.FORBIDDEN)) {
                throw new NoPermissionException(e.getMessage());
            }
            throw new HttpClientException(e.getMessage());
        } catch (HttpServerException e) {
            throw new HttpServerException(e.getMessage());
        }

        RepoVo repoVo;
        try {
            repoVo = MAPPER.readValue(entity.getBody(), RepoVo.class);
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }

        return repoVo;
    }

    /**
     * 获取Gitee平台仓库成员列表
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return Gitee仓库成员值对象列表
     * @throws NoPermissionException  无权限访问仓库时抛出
     * @throws HttpClientException    客户端请求错误时抛出
     * @throws HttpServerException    服务器端错误时抛出
     * @throws JsonParseException     JSON解析失败时抛出
     */
    @Override
    public List<? extends IRepoMemberVo> getRepoMembers(String accessToken, String gitRepo, String gitRepoOwner) {
        String repoMemberUrl = this.oAuth2Properties.getGitee().getApiUrl() + "repos/" +
                gitRepoOwner + "/" + gitRepo + "/" + "collaborators" + "?access_token=" + accessToken
                + "&page=1&per_page=1000";
        ResponseEntity<String> entity;
        try {
            entity = this.restTemplate.exchange(
                    repoMemberUrl,
                    HttpMethod.GET,
                    null,
                    String.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED) ||
                    e.getStatusCode().equals(HttpStatus.FORBIDDEN)) {
                throw new NoPermissionException(e.getMessage());
            }
            throw new HttpClientException(e.getMessage());
        } catch (HttpServerException e) {
            throw new HttpServerException(e.getMessage());
        }
        List<RepoMembersVo> repoMembersVos;
        try {
            repoMembersVos = MAPPER.readValue(entity.getBody(), new TypeReference<>() {
            });
            repoMembersVos.forEach(m -> m.setOwner(gitRepoOwner));
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }

        return repoMembersVos;
    }

    /**
     * 获取Gitee平台仓库所有分支
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return Gitee分支信息值对象
     * @throws NoPermissionException  无权限访问仓库时抛出
     * @throws HttpClientException    客户端请求错误时抛出
     * @throws HttpServerException    服务器端错误时抛出
     * @throws JsonParseException     JSON解析失败时抛出
     */
    @Override
    public IBranchesVo getBranches(String accessToken, String gitRepo, String gitRepoOwner) {
        String branchesUrl = this.oAuth2Properties.getGitee().getApiUrl() + "repos/" +
                gitRepoOwner + "/" + gitRepo + "/branches" + "?access_token=" + accessToken;
        ResponseEntity<String> entity;
        try {
            entity = this.restTemplate.exchange(
                    branchesUrl,
                    HttpMethod.GET,
                    null,
                    String.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED) ||
                    e.getStatusCode().equals(HttpStatus.FORBIDDEN)) {
                throw new NoPermissionException(e.getMessage());
            }
            throw new HttpClientException(e.getMessage());
        } catch (HttpServerException e) {
            throw new HttpServerException(e.getMessage());
        }

        List<BranchesVo.Branch> branches;
        try {
            branches = MAPPER.readValue(entity.getBody(), new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            throw new JsonParseException(e.getMessage());
        }
        return BranchesVo.builder()
                .branches(branches)
                .build();
    }

    /**
     * 检查用户是否为Gitee平台指定组织的成员
     * <p>
     * 通过查询用户在组织中的成员资格来判断，并验证用户角色是否在允许的角色列表中
     *
     * @param accessToken OAuth2访问令牌
     * @param org         组织标识
     * @param userId      用户ID（Gitee平台未使用）
     * @param username    用户名（Gitee平台未使用）
     * @return 如果用户是组织成员且角色在允许列表中则返回true，否则返回false
     * @throws NoPermissionException  无权限时抛出
     * @throws HttpClientException    客户端请求错误时抛出
     * @throws HttpServerException    服务器端错误时抛出
     */
    @Override
    public boolean checkOrganizationMember(String accessToken, String org, String userId, String username) {
        var url = this.oAuth2Properties.getGitee().getApiUrl() + "user/memberships/orgs/{org}" + "?access_token=" + accessToken;
        var pathParam = Map.of("org", org);
        try {
            var entity = this.restTemplate.exchange(url, HttpMethod.GET, null, OrgMemberVo.class, pathParam);
            assert entity.getBody() != null;
            return this.oAuth2Properties.getGitee().findRoles(org).contains(entity.getBody().getRole());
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
