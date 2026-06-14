package dev.jianmu.workflow.aggregate.definition;

import dev.jianmu.workflow.aggregate.parameter.Parameter;

/**
 * 任务参数，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 表示异步任务节点的参数定义，包含参数引用名称、参数类型和参数表达式。
 * 表达式在运行时通过表达式语言服务计算得到最终的参数值。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-09-04
 */
public class TaskParameter {
    /** 参数引用名称 */
    private String ref;
    /** 参数类型 */
    private Parameter.Type type;
    /** 参数表达式 */
    private String expression;

    /**
     * 获取参数引用名称。
     *
     * @return 参数引用名称
     */
    public String getRef() {
        return ref;
    }

    /**
     * 获取参数类型。
     *
     * @return 参数类型
     */
    public Parameter.Type getType() {
        return type;
    }

    /**
     * 获取参数表达式。
     *
     * @return 参数表达式字符串
     */
    public String getExpression() {
        return expression;
    }

    /**
     * TaskParameter构建器，使用Builder模式创建TaskParameter实例。
     */
    public static final class Builder {
        /** 参数引用名称 */
        private String ref;
        /** 参数类型 */
        private Parameter.Type type;
        /** 参数表达式 */
        private String expression;

        private Builder() {
        }

        /**
         * 创建TaskParameter构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aTaskParameter() {
            return new Builder();
        }

        /**
         * 设置参数引用名称。
         *
         * @param ref 参数引用名称
         * @return 构建器实例
         */
        public Builder ref(String ref) {
            this.ref = ref;
            return this;
        }

        /**
         * 设置参数类型。
         *
         * @param type 参数类型
         * @return 构建器实例
         */
        public Builder type(Parameter.Type type) {
            this.type = type;
            return this;
        }

        /**
         * 设置参数表达式。
         *
         * @param expression 参数表达式字符串
         * @return 构建器实例
         */
        public Builder expression(String expression) {
            this.expression = expression;
            return this;
        }

        /**
         * 构建TaskParameter实例。
         *
         * @return 构建完成的TaskParameter实例
         */
        public TaskParameter build() {
            TaskParameter taskParameter = new TaskParameter();
            taskParameter.expression = this.expression;
            taskParameter.type = this.type;
            taskParameter.ref = this.ref;
            return taskParameter;
        }
    }
}
