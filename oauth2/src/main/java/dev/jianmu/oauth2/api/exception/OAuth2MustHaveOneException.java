package dev.jianmu.oauth2.api.exception;

/**
 * OAuth2必须配置一个异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当OAuth2配置项存在但未配置任何第三方平台时抛出此异常，
 * 确保至少配置一个有效的OAuth2平台。
 *
 * @author huangxi
 * @create 2022-07-01 18:01
 */
public class OAuth2MustHaveOneException extends RuntimeException{
    /**
     * 构造函数，使用自定义错误消息
     *
     * @param message 自定义错误消息
     */
    public OAuth2MustHaveOneException(String message) {
        super(message);
    }
}
