package dev.jianmu.workflow.aggregate.definition;

/**
 * 环路对，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 表示当前节点在某一环路中时，该环路对应的上游与下游节点引用。
 * 用于流程执行时的环路检测和并发汇聚判断。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-03-20
 */
public class LoopPair {
    /** 环路源节点引用 */
    private String source;
    /** 环路目标节点引用 */
    private String target;

    /**
     * 获取环路源节点引用。
     *
     * @return 源节点引用名称
     */
    public String getSource() {
        return source;
    }

    /**
     * 获取环路目标节点引用。
     *
     * @return 目标节点引用名称
     */
    public String getTarget() {
        return target;
    }

    /**
     * LoopPair构建器，使用Builder模式创建LoopPair实例。
     */
    public static final class Builder {
        /** 环路源节点引用 */
        private String source;
        /** 环路目标节点引用 */
        private String target;

        private Builder() {
        }

        /**
         * 创建LoopPair构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aLoopPair() {
            return new Builder();
        }

        /**
         * 设置环路源节点引用。
         *
         * @param source 源节点引用名称
         * @return 构建器实例
         */
        public Builder source(String source) {
            this.source = source;
            return this;
        }

        /**
         * 设置环路目标节点引用。
         *
         * @param target 目标节点引用名称
         * @return 构建器实例
         */
        public Builder target(String target) {
            this.target = target;
            return this;
        }

        /**
         * 构建LoopPair实例。
         *
         * @return 构建完成的LoopPair实例
         */
        public LoopPair build() {
            LoopPair loopPair = new LoopPair();
            loopPair.source = this.source;
            loopPair.target = this.target;
            return loopPair;
        }
    }
}
