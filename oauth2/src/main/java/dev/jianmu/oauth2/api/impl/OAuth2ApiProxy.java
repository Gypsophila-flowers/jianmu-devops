package dev.jianmu.oauth2.api.impl;

import dev.jianmu.oauth2.api.OAuth2Api;
import dev.jianmu.oauth2.api.enumeration.ThirdPartyTypeEnum;
import dev.jianmu.oauth2.api.exception.NotSupportedThirdPartPlatformException;
import dev.jianmu.oauth2.api.utils.ApplicationContextUtils;
import dev.jianmu.oauth2.api.vo.IBranchesVo;
import dev.jianmu.oauth2.api.vo.IRepoMemberVo;
import dev.jianmu.oauth2.api.vo.IRepoVo;
import dev.jianmu.oauth2.api.vo.IUserInfoVo;
import lombok.Builder;

import java.util.List;

/**
 * OAuth2 API代理类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 使用代理模式，根据配置的第三方平台类型（Gitee、Gitlink、GitLab、Gitea）
 * 将OAuth2Api接口的调用委托给对应平台的具体实现类，实现多平台透明切换。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
@Builder
public class OAuth2ApiProxy implements OAuth2Api {
    /**
     * 第三方平台类型，用于路由到对应的API实现
     */
    private ThirdPartyTypeEnum thirdPartyType;

    /**
     * 根据第三方平台类型获取对应的API实现实例
     *
     * @return 对应平台的OAuth2Api实现实例
     * @throws NotSupportedThirdPartPlatformException 当平台类型不支持时抛出
     */
    private OAuth2Api getApi() {
        switch (this.thirdPartyType) {
            case GITEE:
                return ApplicationContextUtils.getBean(GiteeApi.class);
            case GITLINK:
                return ApplicationContextUtils.getBean(GitlinkApi.class);
            case GITLAB:
                return ApplicationContextUtils.getBean(GitLabApi.class);
            case GITEA:
                return ApplicationContextUtils.getBean(GiteaApi.class);
            default:
                throw new NotSupportedThirdPartPlatformException();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAuthUrl(String redirectUri) {
        return this.getApi().getAuthUrl(redirectUri);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAccessToken(String code, String redirectUri) {
        return this.getApi().getAccessToken(code, redirectUri);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public IUserInfoVo getUserInfo(String token) {
        return this.getApi().getUserInfo(token);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public IRepoVo getRepo(String accessToken, String gitRepo, String gitRepoOwner) {
        return this.getApi().getRepo(accessToken, gitRepo, gitRepoOwner);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<? extends IRepoMemberVo> getRepoMembers(String accessToken, String gitRepo, String gitRepoOwner) {
        return this.getApi().getRepoMembers(accessToken, gitRepo, gitRepoOwner);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public IBranchesVo getBranches(String accessToken, String gitRepo, String gitRepoOwner) {
        return this.getApi().getBranches(accessToken, gitRepo, gitRepoOwner);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean checkOrganizationMember(String accessToken, String org, String userId, String username) {
        return this.getApi().checkOrganizationMember(accessToken, org, userId, username);
    }

}
