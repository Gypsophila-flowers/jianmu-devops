package dev.jianmu.workflow.aggregate.definition;

/**
 * 全局参数，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 表示流程级别的全局参数定义，包含参数名称、类型和值。
 * 全局参数可在流程的所有任务节点中引用。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-09-04
 */
public class GlobalParameter {
    /** 参数名称 */
    private String name;
    /** 参数类型 */
    private String type;
    /** 参数值 */
    private Object value;

    /**
     * 获取参数名称。
     *
     * @return 参数名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取参数类型。
     *
     * @return 参数类型字符串
     */
    public String getType() {
        return type;
    }

    /**
     * 获取参数值。
     *
     * @return 参数值
     */
    public Object getValue() {
        return value;
    }

    /**
     * GlobalParameter构建器，使用Builder模式创建GlobalParameter实例。
     */
    public static final class Builder {
        /** 参数名称 */
        private String name;
        /** 参数类型 */
        private String type;
        /** 参数值 */
        private Object value;

        private Builder() {
        }

        /**
         * 创建GlobalParameter构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aGlobalParameter() {
            return new Builder();
        }

        /**
         * 设置参数名称。
         *
         * @param name 参数名称
         * @return 构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置参数类型。
         *
         * @param type 参数类型
         * @return 构建器实例
         */
        public Builder type(String type) {
            this.type = type;
            return this;
        }

        /**
         * 设置参数值。
         *
         * @param value 参数值
         * @return 构建器实例
         */
        public Builder value(Object value) {
            this.value = value;
            return this;
        }

        /**
         * 构建GlobalParameter实例。
         *
         * @return 构建完成的GlobalParameter实例
         */
        public GlobalParameter build() {
            GlobalParameter globalParameter = new GlobalParameter();
            globalParameter.value = this.value;
            globalParameter.type = this.type;
            globalParameter.name = this.name;
            return globalParameter;
        }
    }
}
