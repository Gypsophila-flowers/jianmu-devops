package dev.jianmu.application.exception;

/**
 * OAuth2入口异常
 * <p>
 * 属于application模块exception包，当OAuth2登录入口出现异常时抛出。
 * </p>
 *
 * @author huangxi
 */
public class OAuth2EntryException extends RuntimeException {
    /**
     * 构造OAuth2入口异常
     *
     * @param message 异常信息
     */
    public OAuth2EntryException(String message) {
        super(message);
    }
}

