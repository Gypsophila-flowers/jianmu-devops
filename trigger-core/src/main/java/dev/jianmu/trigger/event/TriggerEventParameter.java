package dev.jianmu.trigger.event;

/**
 * 触发器事件参数
 * <p>
 * 属于 trigger-core 模块，是触发器事件中的参数值对象。
 * 描述触发事件携带的单个参数信息，包括参数名称、类型、实际值
 * 以及关联的流程参数ID，用于将触发参数映射到流程定义的参数上。
 * </p>
 *
 * @author Ethan Liu
 */
public class TriggerEventParameter {
    /** 参数名称 */
    private String name;
    /** 参数类型标识 */
    private String type;
    /** 参数的实际值 */
    private String value;
    /** 关联的流程参数ID，用于将触发事件参数映射到流程定义中对应的参数 */
    private String parameterId;

    /**
     * 获取参数名称
     *
     * @return 参数名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取参数类型
     *
     * @return 参数类型标识
     */
    public String getType() {
        return type;
    }

    /**
     * 获取参数值
     *
     * @return 参数的实际值
     */
    public String getValue() {
        return value;
    }

    /**
     * 获取关联的流程参数ID
     * <p>
     * 该ID用于将触发事件参数映射到流程定义中对应的参数
     * </p>
     *
     * @return 流程参数ID
     */
    public String getParameterId() {
        return parameterId;
    }

    /**
     * 触发器事件参数构建器
     * <p>
     * 采用建造者模式创建 TriggerEventParameter 实例
     * </p>
     */
    public static final class Builder {
        /** 参数名称 */
        private String name;
        /** 参数类型标识 */
        private String type;
        /** 参数的实际值 */
        private String value;
        /** 关联的流程参数ID */
        private String parameterId;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建触发器事件参数构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aTriggerParameter() {
            return new Builder();
        }

        /**
         * 设置参数名称
         *
         * @param name 参数名称
         * @return 当前构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置参数类型
         *
         * @param type 参数类型标识
         * @return 当前构建器实例
         */
        public Builder type(String type) {
            this.type = type;
            return this;
        }

        /**
         * 设置参数值
         *
         * @param value 参数的实际值
         * @return 当前构建器实例
         */
        public Builder value(String value) {
            this.value = value;
            return this;
        }

        /**
         * 设置关联的流程参数ID
         *
         * @param parameterId 流程参数ID
         * @return 当前构建器实例
         */
        public Builder parameterId(String parameterId) {
            this.parameterId = parameterId;
            return this;
        }

        /**
         * 构建触发器事件参数实例
         *
         * @return 构建完成的 TriggerEventParameter 实例
         */
        public TriggerEventParameter build() {
            TriggerEventParameter triggerEventParameter = new TriggerEventParameter();
            triggerEventParameter.value = this.value;
            triggerEventParameter.parameterId = this.parameterId;
            triggerEventParameter.type = this.type;
            triggerEventParameter.name = this.name;
            return triggerEventParameter;
        }
    }
}
