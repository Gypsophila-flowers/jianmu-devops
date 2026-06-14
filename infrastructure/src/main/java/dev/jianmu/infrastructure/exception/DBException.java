package dev.jianmu.infrastructure.exception;

/**
 * 数据库异常定义类
 * <p>
 * 属于 infrastructure 模块 exception 子包，定义数据库操作相关的运行时异常。
 * 包含乐观锁冲突、插入失败、更新失败、删除失败、清理失败和数据未找到等异常类型。
 * </p>
 *
 * @author Ethan Liu
 */
public class DBException {
    /**
     * 乐观锁冲突异常
     */
    public static class OptimisticLocking extends RuntimeException {
        /**
         * 使用错误消息构造乐观锁冲突异常
         *
         * @param message 错误描述信息
         */
        public OptimisticLocking(String message) {
            super(message);
        }
    }

    /**
     * 数据插入失败异常
     */
    public static class InsertFailed extends RuntimeException {
        /**
         * 使用错误消息构造插入失败异常
         *
         * @param message 错误描述信息
         */
        public InsertFailed(String message) {
            super(message);
        }
    }

    /**
     * 数据更新失败异常
     */
    public static class UpdateFailed extends RuntimeException {
        /**
         * 使用错误消息构造更新失败异常
         *
         * @param message 错误描述信息
         */
        public UpdateFailed(String message) {
            super(message);
        }
    }

    /**
     * 数据删除失败异常
     */
    public static class DeleteFailed extends RuntimeException {
        /**
         * 使用错误消息构造删除失败异常
         *
         * @param message 错误描述信息
         */
        public DeleteFailed(String message) {
            super(message);
        }
    }

    /**
     * 数据清理失败异常
     */
    public static class CleanupFailed extends RuntimeException {
        /**
         * 使用错误消息构造清理失败异常
         *
         * @param message 错误描述信息
         */
        public CleanupFailed(String message) {
            super(message);
        }
    }

    /**
     * 数据未找到异常
     */
    public static class DataNotFound extends RuntimeException {
        /**
         * 使用错误消息构造数据未找到异常
         *
         * @param message 错误描述信息
         */
        public DataNotFound(String message) {
            super(message);
        }
    }
}
