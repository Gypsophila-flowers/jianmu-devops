package dev.jianmu.application.exception;

/**
 * 数据未找到异常
 * <p>
 * 属于application模块exception包，当查询的数据不存在时抛出。
 * </p>
 *
 * @author Ethan Liu
 */
public class DataNotFoundException extends RuntimeException {
    /**
     * 构造数据未找到异常
     *
     * @param message 异常信息
     */
    public DataNotFoundException(String message) {
        super(message);
    }
}
