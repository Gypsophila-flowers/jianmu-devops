package dev.jianmu.application.exception;

/**
 * OAuth2未授权异常
 * <p>
 * 属于application模块exception包，当OAuth2授权失败时抛出。
 * </p>
 *
 * @author huangxi
 */
public class OAuth2IsNotAuthorizedException extends RuntimeException{
    /**
     * 构造OAuth2未授权异常
     *
     * @param message 异常信息
     */
    public OAuth2IsNotAuthorizedException(String message) {
        super(message);
    }
}
