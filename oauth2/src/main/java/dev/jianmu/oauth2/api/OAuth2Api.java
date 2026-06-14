package dev.jianmu.oauth2.api;

import dev.jianmu.oauth2.api.vo.IBranchesVo;
import dev.jianmu.oauth2.api.vo.IRepoMemberVo;
import dev.jianmu.oauth2.api.vo.IRepoVo;
import dev.jianmu.oauth2.api.vo.IUserInfoVo;

import java.util.List;

/**
 * OAuth2统一API接口
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 定义了OAuth2认证与第三方Git平台交互的核心方法，包括获取授权地址、获取访问令牌、
 * 获取用户信息、获取仓库信息、获取仓库成员、获取分支列表以及检查组织成员等功能。
 * 不同的第三方平台（Gitee、Gitlink、GitLab、Gitea）分别实现此接口。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
public interface OAuth2Api {
    /**
     * 获取OAuth2授权地址
     *
     * @param redirectUri 回调地址，授权成功后重定向的URI
     * @return OAuth2授权页面的完整URL
     */
    String getAuthUrl(String redirectUri);

    /**
     * 通过授权码获取访问令牌
     *
     * @param code        OAuth2授权码
     * @param redirectUri 回调地址，需与获取授权码时一致
     * @return 访问令牌字符串
     */
     String getAccessToken(String code, String redirectUri);

    /**
     * 通过访问令牌获取用户信息
     *
     * @param accessToken OAuth2访问令牌
     * @return 用户信息值对象
     */
    IUserInfoVo getUserInfo(String accessToken);

    /**
     * 获取仓库详细信息
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return 仓库信息值对象
     */
    IRepoVo getRepo(String accessToken, String gitRepo, String gitRepoOwner);

    /**
     * 获取仓库成员列表
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return 仓库成员值对象列表
     */
    List<? extends IRepoMemberVo> getRepoMembers(String accessToken, String gitRepo, String gitRepoOwner);

    /**
     * 获取仓库所有分支
     *
     * @param accessToken   OAuth2访问令牌
     * @param gitRepo       仓库名称
     * @param gitRepoOwner  仓库所有者
     * @return 分支信息值对象
     */
    IBranchesVo getBranches(String accessToken, String gitRepo, String gitRepoOwner);

    /**
     * 检查用户是否为指定组织的成员
     *
     * @param accessToken OAuth2访问令牌
     * @param org         组织标识
     * @param userId      用户ID
     * @param username    用户名
     * @return 如果用户是组织成员则返回true，否则返回false
     */
    boolean checkOrganizationMember(String accessToken, String org, String userId, String username);
}
