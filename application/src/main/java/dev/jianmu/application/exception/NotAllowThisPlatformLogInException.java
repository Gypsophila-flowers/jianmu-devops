package dev.jianmu.application.exception;

/**
 * 不允许此平台登录异常
 * <p>
 * 属于application模块exception包，当用户尝试从不允许的OAuth2平台登录时抛出。
 * </p>
 *
 * @author huangxi
 */
public class NotAllowThisPlatformLogInException extends RuntimeException {
    /**
     * 构造不允许此平台登录异常
     *
     * @param message 异常信息
     */
    public NotAllowThisPlatformLogInException(String message) {
        super(message);
    }
}
