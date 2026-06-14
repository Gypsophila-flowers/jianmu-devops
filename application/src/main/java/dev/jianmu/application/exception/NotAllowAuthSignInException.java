package dev.jianmu.application.exception;

/**
 * 不允许第三方认证登录异常
 * <p>
 * 属于application模块exception包，当系统不允许第三方认证登录时抛出。
 * </p>
 *
 * @author huangxi
 */
public class NotAllowAuthSignInException extends RuntimeException{
    /**
     * 构造不允许第三方认证登录异常
     *
     * @param message 异常信息
     */
    public NotAllowAuthSignInException(String message) {
        super(message);
    }
}
