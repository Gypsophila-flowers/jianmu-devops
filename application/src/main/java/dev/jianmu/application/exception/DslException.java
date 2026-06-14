package dev.jianmu.application.exception;

/**
 * DSL异常
 * <p>
 * 属于application模块exception包，当DSL语法解析或校验出现错误时抛出。
 * </p>
 *
 * @author Ethan Liu
 */
public class DslException extends RuntimeException {
    /**
     * 构造DSL异常
     *
     * @param message 异常信息
     */
    public DslException(String message) {
        super(message);
    }
}
