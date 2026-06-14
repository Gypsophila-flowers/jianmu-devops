package dev.jianmu.oauth2.api.config;

import dev.jianmu.oauth2.api.enumeration.ThirdPartyTypeEnum;
import dev.jianmu.oauth2.api.exception.OAuth2MustHaveOneException;
import dev.jianmu.oauth2.api.exception.OAuth2OnlyHaveOneException;
import dev.jianmu.oauth2.api.vo.AllowLoginVo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

/**
 * OAuth2配置属性类
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 统一管理OAuth2模块的所有配置属性，包括各第三方平台的配置和全局设置。
 * 实现InitializingBean接口，在Bean初始化后校验配置的合法性（必须且只能配置一个平台）。
 * 实现EnvironmentAware接口，用于获取Spring环境变量。
 *
 * @author huangxi
 * @create 2022-06-30 18:21
 */
@Setter
@Getter
@Component
@Validated
@ConfigurationProperties(prefix = "jianmu.oauth2")
public class OAuth2Properties implements InitializingBean, EnvironmentAware {
    /**
     * 是否启用OAuth2入口
     */
    private boolean entry = false;
    /**
     * 是否允许自动注册
     */
    private boolean allowRegistration = true;
    /**
     * Gitee平台配置
     */
    private GiteeConfigProperties gitee;
    /**
     * Gitlink平台配置
     */
    private GitlinkConfigProperties gitlink;
    /**
     * GitLab平台配置
     */
    private GitLabConfigProperties gitlab;
    /**
     * Gitea平台配置
     */
    private GiteaConfigProperties gitea;
    /**
     * Spring环境变量
     */
    private Environment environment;

    /**
     * 获取当前已配置平台的客户端密钥
     *
     * @return 客户端密钥，无配置时返回null
     */
    public String getClientSecret() {
        if (this.gitee != null) {
            return this.gitee.getClientSecret();
        }
        if (this.gitlink != null) {
            return this.gitlink.getClientSecret();
        }
        if (this.gitlab != null) {
            return this.gitlab.getClientSecret();
        }
        if (this.gitea != null) {
            return this.gitea.getClientSecret();
        }
        return null;
    }

    /**
     * 获取当前已配置平台的允许登录配置
     *
     * @return 允许登录配置值对象，无配置时返回null
     */
    public AllowLoginVo getAllowLogin() {
        if (this.gitee != null) {
            return this.gitee.getAllowLogin();
        }
        if (this.gitlink != null) {
            return this.gitlink.getAllowLogin();
        }
        if (this.gitlab != null) {
            return this.gitlab.getAllowLogin();
        }
        if (this.gitea != null) {
            return this.gitea.getAllowLogin();
        }
        return null;
    }

    /**
     * 获取当前已配置的第三方平台类型名称
     *
     * @return 平台类型枚举名称，无配置时返回空字符串
     */
    public String getThirdPartyType() {
        if (gitlink != null) {
            return ThirdPartyTypeEnum.GITLINK.name();
        }
        if (gitee != null) {
            return ThirdPartyTypeEnum.GITEE.name();
        }
        if (gitlab != null) {
            return ThirdPartyTypeEnum.GITLAB.name();
        }
        if (gitea != null) {
            return ThirdPartyTypeEnum.GITEA.name();
        }
        return "";
    }

    /**
     * Bean初始化后校验配置合法性
     * <p>
     * 校验规则：当OAuth2配置存在时，必须且只能配置一个第三方平台
     *
     * @throws OAuth2MustHaveOneException 配置存在但未指定任何平台时抛出
     * @throws OAuth2OnlyHaveOneException 配置了多个平台时抛出
     */
    @Override
    public void afterPropertiesSet() {
        if (Objects.equals(environment.getProperty("jianmu.oauth2"), "")) {
            throw new OAuth2MustHaveOneException("oauth2配置必须存在一个");
        }

        int total = 0;
        if (this.gitee != null) {
            total++;
        }
        if (this.gitlink != null) {
            total++;
        }
        if (this.gitlab != null) {
            total++;
        }
        if (this.gitea != null) {
            total++;
        }
        if (total > 1) {
            throw new OAuth2OnlyHaveOneException("oauth2不可以同时配置两个及以上");
        }
    }

    /**
     * 设置Spring环境变量
     *
     * @param environment Spring环境变量对象
     */
    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }
}
