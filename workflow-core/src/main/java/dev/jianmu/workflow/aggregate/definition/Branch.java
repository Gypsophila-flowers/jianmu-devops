package dev.jianmu.workflow.aggregate.definition;

/**
 * 条件分支，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 表示网关中的一个分支，包含匹配条件、目标节点引用和是否为环回分支的标记。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-03-01
 */
public class Branch {
    /** 匹配条件值 */
    private Object matchedCondition;
    /** 目标节点引用名称 */
    private String target;
    /** 是否为环回分支 */
    private boolean loop;

    private Branch() {
    }

    /**
     * 获取匹配条件值。
     *
     * @return 匹配条件值
     */
    public Object getMatchedCondition() {
        return matchedCondition;
    }

    /**
     * 获取目标节点引用名称。
     *
     * @return 目标节点引用名称
     */
    public String getTarget() {
        return target;
    }

    /**
     * 判断是否为环回分支。
     *
     * @return 若为环回分支返回true，否则返回false
     */
    public boolean isLoop() {
        return loop;
    }

    /**
     * 设置是否为环回分支。
     *
     * @param loop 是否为环回分支
     */
    public void setLoop(boolean loop) {
        this.loop = loop;
    }

    /**
     * Branch构建器，使用Builder模式创建Branch实例。
     */
    public static final class Builder {
        /** 匹配条件值 */
        private Object matchedCondition;
        /** 目标节点引用名称 */
        private String target;
        /** 是否为环回分支，默认false */
        private boolean loop = false;

        private Builder() {
        }

        /**
         * 创建Branch构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aBranch() {
            return new Builder();
        }

        /**
         * 设置匹配条件值。
         *
         * @param matchedCondition 匹配条件值
         * @return 构建器实例
         */
        public Builder matchedCondition(Object matchedCondition) {
            this.matchedCondition = matchedCondition;
            return this;
        }

        /**
         * 设置目标节点引用名称。
         *
         * @param target 目标节点引用名称
         * @return 构建器实例
         */
        public Builder target(String target) {
            this.target = target;
            return this;
        }

        /**
         * 设置是否为环回分支。
         *
         * @param loop 是否为环回分支
         * @return 构建器实例
         */
        public Builder loop(boolean loop) {
            this.loop = loop;
            return this;
        }

        /**
         * 构建Branch实例。
         *
         * @return 构建完成的Branch实例
         */
        public Branch build() {
            Branch branch = new Branch();
            branch.target = this.target;
            branch.loop = this.loop;
            branch.matchedCondition = this.matchedCondition;
            return branch;
        }
    }
}
