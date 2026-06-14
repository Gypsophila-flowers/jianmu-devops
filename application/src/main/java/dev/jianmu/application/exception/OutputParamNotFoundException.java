package dev.jianmu.application.exception;

/**
 * 输出参数未找到异常
 * <p>
 * 属于application模块exception包，当任务节点的必填输出参数为空时抛出。
 * </p>
 *
 * @author daihw
 */
public class OutputParamNotFoundException extends RuntimeException {
    /**
     * 构造输出参数未找到异常
     *
     * @param message 异常信息
     */
    public OutputParamNotFoundException(String message) {
        super(message);
    }
}
