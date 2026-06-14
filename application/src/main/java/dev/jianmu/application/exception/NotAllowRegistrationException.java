package dev.jianmu.application.exception;

/**
 * 不允许注册异常
 * <p>
 * 属于application模块exception包，当系统不允许新用户注册时抛出。
 * </p>
 *
 * @author huangxi
 */
public class NotAllowRegistrationException extends RuntimeException {
    /**
     * 构造不允许注册异常
     *
     * @param message 异常信息
     */
    public NotAllowRegistrationException(String message) {
        super(message);
    }
}
