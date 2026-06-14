package dev.jianmu.oauth2.api.exception;

/**
 * OAuth2只能配置一个异常
 * <p>
 * 所属模块：jianmu-oauth2
 * <p>
 * 当OAuth2同时配置了两个及以上第三方平台时抛出此异常，
 * 确保同一时间只使用一个OAuth2平台。
 *
 * @author huangxi
 * @create 2022-07-01 11:04
 */
public class OAuth2OnlyHaveOneException extends RuntimeException{
    /**
     * 构造函数，使用自定义错误消息
     *
     * @param message 自定义错误消息
     */
    public OAuth2OnlyHaveOneException(String message) {
        super(message);
    }
}
