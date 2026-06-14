package dev.jianmu.infrastructure.storage;

/**
 * 存储文件未找到异常
 * <p>
 * 属于 infrastructure 模块 storage 子包，当访问的存储文件不存在时抛出此异常。
 * 继承自 {@link StorageException}。
 * </p>
 *
 * @author Ethan Liu
 */
public class StorageFileNotFoundException extends StorageException {
    /**
     * 使用错误消息构造异常
     *
     * @param message 错误描述信息
     */
    public StorageFileNotFoundException(String message) {
        super(message);
    }

    /**
     * 使用错误消息和原因构造异常
     *
     * @param message 错误描述信息
     * @param cause   导致异常的原始原因
     */
    public StorageFileNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
