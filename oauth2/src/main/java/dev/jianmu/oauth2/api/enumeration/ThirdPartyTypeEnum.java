package dev.jianmu.oauth2.api.enumeration;

/**
 * 第三方平台类型枚举
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 定义OAuth2模块支持的第三方Git平台类型，
 * 用于在OAuth2ApiProxy中根据平台类型路由到对应的API实现。
 *
 * @author huangxi
 * @create 2021-06-30 14:08
 */
public enum ThirdPartyTypeEnum {
    /**
     * Gitee平台
     */
    GITEE,
    /**
     * Gitlink（原Trustie）平台
     */
    GITLINK,
    /**
     * GitLab平台
     */
    GITLAB,
    /**
     * Gitea平台
     */
    GITEA
}
