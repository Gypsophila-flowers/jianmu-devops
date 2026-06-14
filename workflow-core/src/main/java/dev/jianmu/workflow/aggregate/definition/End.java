package dev.jianmu.workflow.aggregate.definition;

/**
 * 结束节点，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 表示流程的终止节点，每个流程有且仅有一个结束节点。
 * 继承自 {@link BaseNode}，使用Builder模式构建实例。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class End extends BaseNode {

    /**
     * 私有构造方法，设置节点类型为当前类名。
     */
    private End() {
        this.type = this.getClass().getSimpleName();
    }

    /**
     * End构建器，使用Builder模式创建End实例。
     */
    public static final class Builder {
        /** 显示名称 */
        protected String name;
        /** 唯一引用名称 */
        protected String ref;
        /** 描述 */
        protected String description;

        private Builder() {
        }

        /**
         * 创建End构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder anEnd() {
            return new Builder();
        }

        /**
         * 设置显示名称。
         *
         * @param name 显示名称
         * @return 构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置唯一引用名称。
         *
         * @param ref 唯一引用名称
         * @return 构建器实例
         */
        public Builder ref(String ref) {
            this.ref = ref;
            return this;
        }

        /**
         * 设置描述。
         *
         * @param description 描述
         * @return 构建器实例
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 构建End实例。
         *
         * @return 构建完成的End实例
         */
        public End build() {
            End end = new End();
            end.name = this.name;
            end.ref = this.ref;
            end.description = this.description;
            return end;
        }
    }
}
