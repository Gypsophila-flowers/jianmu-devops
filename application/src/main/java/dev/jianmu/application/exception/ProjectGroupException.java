package dev.jianmu.application.exception;

/**
 * 项目组异常
 * <p>
 * 属于application模块exception包，当项目组操作不合法（如删除默认分组）时抛出。
 * </p>
 *
 * @author Daihw
 */
public class ProjectGroupException extends RuntimeException {
    /**
     * 构造项目组异常
     *
     * @param message 异常信息
     */
    public ProjectGroupException(String message) {
        super(message);
    }
}
