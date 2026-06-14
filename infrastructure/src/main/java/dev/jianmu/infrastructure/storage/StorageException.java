package dev.jianmu.infrastructure.storage;

/**
 * 存储异常基类
 * <p>
 * 属于 infrastructure 模块 storage 子包，作为所有存储相关异常的基类。
 * 继承自 {@link RuntimeException}，用于表示文件存储操作中的运行时异常。
 * </p>
 *
 * @author Ethan Liu
 */
public class StorageException extends RuntimeException {
    /**
     * 使用错误消息构造异常
     *
     * @param message 错误描述信息
     */
    public StorageException(String message) {
        super(message);
    }

    /**
     * 使用错误消息和原因构造异常
     *
     * @param message 错误描述信息
     * @param cause   导致异常的原始原因
     */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
