package dev.jianmu.node.definition.aggregate;

/**
 * 节点参数聚合
 * <p>
 * 属于 node-definition 模块，表示节点定义中输入或输出参数的描述信息。
 * 每个参数包含显示名称、唯一引用名称、参数类型、描述、参数引用ID、参数值以及是否必填等属性。
 * 使用 Builder 模式构建实例。
 * </p>
 *
 * @author Ethan Liu
 */
public class NodeParameter {
    /** 参数显示名称 */
    private String name;
    /** 参数唯一引用名称 */
    private String ref;
    /** 参数类型 */
    private String type;
    /** 参数描述 */
    private String description;
    /** 参数引用ID */
    private String parameterId;
    /** 参数值 */
    private Object value;
    /** 是否必填 */
    private Boolean required = false;

    /**
     * 获取参数显示名称
     *
     * @return 参数显示名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取参数唯一引用名称
     *
     * @return 参数引用名称
     */
    public String getRef() {
        return ref;
    }

    /**
     * 获取参数类型
     *
     * @return 参数类型字符串
     */
    public String getType() {
        return type;
    }

    /**
     * 获取参数描述
     *
     * @return 参数描述信息
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取参数引用ID
     *
     * @return 参数引用ID
     */
    public String getParameterId() {
        return parameterId;
    }

    /**
     * 获取参数值
     *
     * @return 参数值对象
     */
    public Object getValue() {
        return value;
    }

    /**
     * 获取参数是否必填
     *
     * @return 是否必填，true 表示必填
     */
    public Boolean getRequired() {
        return required;
    }


    /**
     * NodeParameter 构建器
     * <p>
     * 使用 Builder 模式构建 NodeParameter 实例，支持链式调用设置各属性。
     * </p>
     */
    public static final class Builder {
        /** 参数显示名称 */
        private String name;
        /** 参数唯一引用名称 */
        private String ref;
        /** 参数类型 */
        private String type;
        /** 参数描述 */
        private String description;
        /** 参数引用ID */
        private String parameterId;
        /** 参数值 */
        private Object value;
        /** 是否必填 */
        private Boolean required;

        /**
         * 私有构造方法，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 NodeParameter 构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aNodeParameter() {
            return new Builder();
        }

        /**
         * 设置参数显示名称
         *
         * @param name 参数显示名称
         * @return 当前 Builder 实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置参数唯一引用名称
         *
         * @param ref 参数引用名称
         * @return 当前 Builder 实例
         */
        public Builder ref(String ref) {
            this.ref = ref;
            return this;
        }

        /**
         * 设置参数类型
         *
         * @param type 参数类型字符串
         * @return 当前 Builder 实例
         */
        public Builder type(String type) {
            this.type = type;
            return this;
        }

        /**
         * 设置参数描述
         *
         * @param description 参数描述信息
         * @return 当前 Builder 实例
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 设置参数引用ID
         *
         * @param parameterId 参数引用ID
         * @return 当前 Builder 实例
         */
        public Builder parameterId(String parameterId) {
            this.parameterId = parameterId;
            return this;
        }

        /**
         * 设置参数值
         *
         * @param value 参数值对象
         * @return 当前 Builder 实例
         */
        public Builder value(Object value) {
            this.value = value;
            return this;
        }

        /**
         * 设置参数是否必填
         *
         * @param required 是否必填
         * @return 当前 Builder 实例
         */
        public Builder required(Boolean required) {
            this.required = required;
            return this;
        }

        /**
         * 构建 NodeParameter 实例
         *
         * @return 构建完成的 NodeParameter 实例
         */
        public NodeParameter build() {
            NodeParameter nodeParameter = new NodeParameter();
            nodeParameter.type = this.type;
            nodeParameter.parameterId = this.parameterId;
            nodeParameter.ref = this.ref;
            nodeParameter.name = this.name;
            nodeParameter.description = this.description;
            nodeParameter.value = this.value;
            nodeParameter.required = this.required;
            return nodeParameter;
        }
    }
}
