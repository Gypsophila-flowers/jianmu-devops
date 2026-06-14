package dev.jianmu.application.exception;

/**
 * OAuth2未配置异常
 * <p>
 * 属于application模块exception包，当OAuth2客户端ID未配置时抛出。
 * </p>
 *
 * @author huangxi
 */
public class OAuth2IsNotConfiguredException extends RuntimeException {
    /**
     * 构造OAuth2未配置异常
     *
     * @param message 异常信息
     */
    public OAuth2IsNotConfiguredException(String message) {
        super(message);
    }
}

