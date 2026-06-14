package dev.jianmu.oauth2.api.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jianmu.oauth2.api.OAuth2Api;
import dev.jianmu.oauth2.api.config.OAuth2Properties;
import dev.jianmu.oauth2.api.exception.*;
import dev.jianmu.oauth2.api.impl.dto.gitlink.LoggingDto;
import dev.jianmu.oauth2.api.impl.vo.gitlink.*;
import dev.jianmu.oauth2.api.vo.IBranchesVo;
import dev.jianmu.oauth2.api.vo.IRepoMemberVo;
import dev.jianmu.oauth2.api.vo.IRepoVo;
import dev.jianmu.oauth2.api.vo.IUserInfoVo;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Gitlink平台OAuth2 API实现类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 实现OAuth2Api接口，封装与Gitlink（原Trustie）平台的OAuth2认证交互逻辑，
 * 包括获取授权地址、获取访问令牌、获取用户信息、获取仓库信息、
 * 获取仓库成员列表和获取分支列表等功能。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Component
public class GitlinkApi implements OAuth2Api {
    /**
     * JSON对象映射器
     */
    private final static ObjectMapper MAPPER = new ObjectMapper();
    /**
     * HTTP请求模板，用于调用Gitlink平台API
     */
    private final RestTemplate restTemplate;
    /**
     * OAuth2配置属性，包含Gitlink平台的连接配置
     */
    private final OAuth2Properties oAuth2Properties;

    /**
     * 构造函数，注入RestTemplate和OAuth2配置属性
     *
     * @param restTemplate      HTTP请求模板
     * @param oAuth2Properties  OAuth2配置属性
     */
    public GitlinkApi(RestTemplate restTemplate, OAuth2Properties oAuth2Properties) {
        this.restTemplate = restTemplate;
        this.oAuth2Properties = oAuth2Properties;
    }

    /**
     * 获取Gitlink平台的OAuth2授权地址
     *
     * @param redirectUri 回调地址，授权成功后重定向的URI
     * @return Gitlink授权页面的完整URL
     */
    @Override
    public String getAuthUrl(String redirectUri) {
        redirectUri = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
        String responseType = URLEncoder.encode(this.oAuth2Properties.getGitlink().getResponseType(), StandardCharsets.UTF_8);
        String callUrl = "/oauth/authorize?client_id=" + URLEncoder.encode(this.oAuth2Properties.getGitlink().getClientId(), StandardCharsets.UTF_8);
        return this.oAuth2Properties.getGitlink().getBaseUrl() + "oauth2?" +
                "call_url=" + callUrl +
                "&redirect_uri=" + redirectUri +
                "&response_type=" + responseType;
    }

    /**
     * 通过授权码获取Gitlink平台的访问令牌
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
        LoggingDto gitlinkLoginVo = LoggingDto.builder()
                .clientId(this.oAuth2Properties.getGitlink().getClientId())
                .clientSecret(this.oAuth2Properties.getGitlink().getClientSecret())
                .code(code)
                .grantType(this.oAuth2Properties.getGitlink().getGrantType())
                .redirectUri(redirectUri)
                .build();
        
        String gitlinkLoginJson;
        try {
            gitlinkLoginJson = MAPPER.writeValueAsString(gitlinkLoginVo);
        } catch (JsonProcessingException e) {
            throw new JsonParseException();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(gitlinkLoginJson, headers);

        // 发送请求, 获取token
        ResponseEntity<String> tokenEntity;
        try {
            tokenEntity = this.restTemplate.exchange(this.oAuth2Properties.getGitlink().getTokenUrl(), HttpMethod.POST, entity, String.class);
        } catch (HttpClientErrorException e) {
            throw new GetTokenRequestParameterErrorException();
        } catch (HttpServerErrorException e2) {
            throw new HttpServerException();
        }

        TokenVo gitlinkTokenVo;
        try {
            gitlinkTokenVo = MAPPER.readValue(tokenEntity.getBody(), TokenVo.class);
        } catch (JsonProcessingException e) {
            throw new JsonParseException();
        }
        return gitlinkTokenVo.getAccessToken();
    }

    /**
     * 通过访问令牌获取Gitlink平台用户信息
     *
     * @param token OAuth2访问令牌
     * @return Gitlink用户信息值对象
     * @throws AccessTokenDoesNotExistException 访问令牌无效或不存在时抛出
     * @throws HttpServerException              服务器端错误时抛出
     * @throws JsonParseException               JSON解析失败时抛出
     */
    @Override
    public IUserInfoVo getUserInfo(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer");
        HttpEntity<MultiValueMap<String, Object>> param = new HttpEntity<>(headers);

        String userTokenInfoUrl = this.oAuth2Properties.getGitlink().getApiUrl() + "users/me.json" + "?access_token=" + token;

        ResponseEntity<String> userInfoEntity;
        try {
            userInfoEntity = this.restTemplate.exchange(
                    userTokenInfoUrl,
                    HttpMethod.GET,
                    param,
                    String.class);
        } catch (HttpClientErrorException e) {
            throw new AccessTokenDoesNotExistException();
        } catch (HttpServerErrorException e2) {
            throw new HttpServerException();
        }

        String userInfo = userInfoEntity.getBody();
        UserInfoVo gitlinkUserInfoVo;
        
        try {
            gitlinkUserInfoVo = MAPPER.readValue(userInfo, UserInfoVo.class);
        } catch (JsonProcessingException e) {
            throw new JsonParseException();
        }

        return gitlinkUserInfoVo;
    }

    /**
     * 获取Gitlink平台仓库详细信息
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return Gitlink仓库信息值对象
     * @throws NoPermissionException  无权限访问仓库时抛出
     * @throws HttpClientException    客户端请求错误时抛出
     * @throws HttpServerException    服务器端错误时抛出
     * @throws JsonParseException     JSON解析失败时抛出
     * @throws UnKnownException       未知错误时抛出
     */
    @Override
    public IRepoVo getRepo(String accessToken, String gitRepo, String gitRepoOwner) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> responseEntity;
        try {
            responseEntity = this.restTemplate.exchange(
                    this.oAuth2Properties.getGitlink().getApiUrl() + gitRepoOwner + "/" + gitRepo + "/detail",
                    HttpMethod.GET,
                    entity,
                    String.class);
        } catch (HttpClientErrorException clientErrorExceptione) {
            throw new HttpClientException();
        } catch (HttpServerErrorException serverErrorException) {
            throw new HttpServerException();
        }
        
        RepoVo gitlinkRepoVo;

        try {
            gitlinkRepoVo = MAPPER.readValue(responseEntity.getBody(), RepoVo.class);
            if (gitlinkRepoVo.getStatus() == HttpStatus.FORBIDDEN.value()) {
                throw new NoPermissionException(gitlinkRepoVo.getMessage());
            }
            if (gitlinkRepoVo.getStatus() != 1) {
                throw new UnKnownException(gitlinkRepoVo.getMessage());
            }
        } catch (JsonProcessingException e) {
            throw new JsonParseException();
        }
        return gitlinkRepoVo;
    }

    /**
     * 获取Gitlink平台仓库成员列表
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return Gitlink仓库成员值对象列表
     * @throws NoPermissionException  无权限访问仓库时抛出
     * @throws HttpClientException    客户端请求错误时抛出
     * @throws HttpServerException    服务器端错误时抛出
     * @throws JsonParseException     JSON解析失败时抛出
     * @throws UnKnownException       未知错误时抛出
     */
    @Override
    public List<? extends IRepoMemberVo> getRepoMembers(String accessToken, String gitRepo, String gitRepoOwner) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> responseEntity;
        try {
            responseEntity = this.restTemplate.exchange(
                    this.oAuth2Properties.getGitlink().getApiUrl()
                            + gitRepoOwner + "/" + gitRepo +
                            "/collaborators.json?page=1&limit=1000",
                    HttpMethod.GET,
                    entity,
                    String.class);
        } catch (HttpClientErrorException clientErrorExceptione) {
            throw new HttpClientException();
        } catch (HttpServerErrorException serverErrorException) {
            throw new HttpServerException();
        }
        
        RepoMembersVo gitlinkRepoMemberVo;
        try {
            gitlinkRepoMemberVo = MAPPER.readValue(responseEntity.getBody(), RepoMembersVo.class);
            if (gitlinkRepoMemberVo.getStatus() != null) {
                if (gitlinkRepoMemberVo.getStatus() == HttpStatus.FORBIDDEN.value()) {
                    throw new NoPermissionException(gitlinkRepoMemberVo.getMessage());
                }
                throw new UnKnownException(gitlinkRepoMemberVo.getMessage());
            }
        } catch (JsonProcessingException e) {
            throw new JsonParseException();
        }
        return gitlinkRepoMemberVo.getMembers();
    }

    /**
     * 获取Gitlink平台仓库所有分支
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return Gitlink分支信息值对象
     * @throws NoPermissionException  无权限访问仓库时抛出
     * @throws HttpClientException    客户端请求错误时抛出
     * @throws HttpServerException    服务器端错误时抛出
     * @throws JsonParseException     JSON解析失败时抛出
     * @throws UnKnownException       未知错误时抛出
     */
    @Override
    public IBranchesVo getBranches(String accessToken, String gitRepo, String gitRepoOwner) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<String> responseEntity;
        try {
            responseEntity = this.restTemplate.exchange(
                    this.oAuth2Properties.getGitlink().getApiUrl()
                            + gitRepoOwner + "/" + gitRepo +
                            "/branches.json",
                    HttpMethod.GET,
                    entity,
                    String.class);
        } catch (HttpClientErrorException clientErrorExceptione) {
            throw new HttpClientException();
        } catch (HttpServerErrorException serverErrorException) {
            throw new HttpServerException();
        }
       
        List<BranchesVo.Branch> branches = null;
        try {
            BranchesVo branchesVo = MAPPER.readValue(responseEntity.getBody(), BranchesVo.class);
            if (branchesVo.getStatus() != null) {
                if (branchesVo.getStatus() == HttpStatus.FORBIDDEN.value()) {
                    throw new NoPermissionException(branchesVo.getMessage());
                }
                throw new UnKnownException(branchesVo.getMessage());
            }
        } catch (JsonProcessingException e) {
            try {
                branches = MAPPER.readValue(responseEntity.getBody(), new TypeReference<>() {
                });
            } catch (JsonProcessingException ex) {
                throw new JsonParseException();
            }
        }
        return BranchesVo.builder()
                .branches(branches).build();
    }

    /**
     * 检查用户是否为Gitlink平台指定组织的成员
     * <p>
     * 当前Gitlink平台暂不支持此功能，始终返回false
     *
     * @param accessToken OAuth2访问令牌
     * @param org         组织标识
     * @param userId      用户ID
     * @param username    用户名
     * @return 始终返回false
     */
    @Override
    public boolean checkOrganizationMember(String accessToken, String org, String userId, String username) {
        return false;
    }
}
