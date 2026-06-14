package dev.jianmu.application.exception;

/**
 * 数据重复异常
 * <p>
 * 属于application模块exception包，当检测到数据重复（如项目组名称重复）时抛出。
 * </p>
 *
 * @author zheng wen
 */
public class RepeatFoundException extends RuntimeException {
    /**
     * 构造数据重复异常
     *
     * @param message 异常信息
     */
    public RepeatFoundException(String message) {
        super(message);
    }
}
