package dev.jianmu.workflow.aggregate.definition;

/**
 * 任务缓存，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 表示异步任务节点的缓存定义，包含源路径和目标路径。
 * 用于任务执行时的缓存挂载配置。
 * </p>
 *
 * @author Daihw
 * @since 2023/3/6
 */
public class TaskCache {
    /** 缓存源路径 */
    private String source;
    /** 缓存目标路径 */
    private String target;

    /**
     * 获取缓存源路径。
     *
     * @return 源路径
     */
    public String getSource() {
        return source;
    }

    /**
     * 获取缓存目标路径。
     *
     * @return 目标路径
     */
    public String getTarget() {
        return target;
    }

    /**
     * TaskCache构建器，使用Builder模式创建TaskCache实例。
     */
    public static final class Builder {
        /** 缓存源路径 */
        private String source;
        /** 缓存目标路径 */
        private String target;

        private Builder() {
        }

        /**
         * 创建TaskCache构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aTaskCache() {
            return new Builder();
        }

        /**
         * 设置缓存源路径。
         *
         * @param source 源路径
         * @return 构建器实例
         */
        public Builder source(String source) {
            this.source = source;
            return this;
        }

        /**
         * 设置缓存目标路径。
         *
         * @param target 目标路径
         * @return 构建器实例
         */
        public Builder target(String target) {
            this.target = target;
            return this;
        }

        /**
         * 构建TaskCache实例。
         *
         * @return 构建完成的TaskCache实例
         */
        public TaskCache build() {
            TaskCache taskCache = new TaskCache();
            taskCache.source = this.source;
            taskCache.target = this.target;
            return taskCache;
        }
    }
}
