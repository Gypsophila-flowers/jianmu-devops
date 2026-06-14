package dev.jianmu.trigger.aggregate;

/**
 * Webhook 参数定义实体
 * <p>
 * 属于 trigger-core 模块，是 Webhook 配置中的参数定义值对象。
 * 描述了从 Webhook 请求负载中提取参数的规则，包括参数名称、类型、
 * 提取表达式、是否必填以及默认值等信息。
 * </p>
 *
 * @author Ethan Liu
 */
public class WebhookParameter {
    /** 参数名称 */
    private String name;
    /** 参数类型标识 */
    private String type;
    /** 参数提取表达式，用于从 Webhook 请求负载中提取参数值 */
    private String exp;
    /** 是否为必填参数，默认为 false */
    private Boolean required = false;
    /** 参数默认值，当请求中未提供该参数时使用 */
    private Object defaultValue;

    /**
     * 判断该参数是否为必填参数
     *
     * @return 如果必填返回 true，否则返回 false
     */
    public boolean isRequired() {
        return required;
    }

    /**
     * 获取参数默认值
     * <p>
     * 当 Webhook 请求中未提供该参数时，使用此默认值
     * </p>
     *
     * @return 参数默认值
     */
    public Object getDefaultValue() {
        return defaultValue;
    }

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
     * 获取参数提取表达式
     * <p>
     * 表达式用于从 Webhook 请求负载中提取对应的参数值
     * </p>
     *
     * @return 参数提取表达式
     */
    public String getExp() {
        return exp;
    }

    /**
     * Webhook 参数构建器
     * <p>
     * 采用建造者模式创建 WebhookParameter 实例
     * </p>
     */
    public static final class Builder {
        /** 参数名称 */
        private String name;
        /** 参数类型标识 */
        private String type;
        /** 参数提取表达式 */
        private String exp;
        /** 是否为必填参数 */
        private Boolean required;
        /** 参数默认值 */
        private Object defaultValue;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 Webhook 参数构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aWebhookParameter() {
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
         * 设置参数提取表达式
         *
         * @param exp 参数提取表达式
         * @return 当前构建器实例
         */
        public Builder exp(String exp) {
            this.exp = exp;
            return this;
        }

        /**
         * 设置参数是否必填
         *
         * @param required 是否必填
         * @return 当前构建器实例
         */
        public Builder required(Boolean required) {
            this.required = required;
            return this;
        }

        /**
         * 设置参数默认值
         *
         * @param defaultValue 参数默认值
         * @return 当前构建器实例
         */
        public Builder defaultVault(Object defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        /**
         * 构建 Webhook 参数实例
         *
         * @return 构建完成的 WebhookParameter 实例
         */
        public WebhookParameter build() {
            WebhookParameter webhookParameter = new WebhookParameter();
            webhookParameter.type = this.type;
            webhookParameter.name = this.name;
            webhookParameter.exp = this.exp;
            webhookParameter.required = this.required;
            webhookParameter.defaultValue = this.defaultValue;
            return webhookParameter;
        }
    }

    /**
     * 返回 Webhook 参数定义的字符串表示
     *
     * @return 包含名称、类型、表达式、是否必填和默认值的字符串表示
     */
    @Override
    public String toString() {
        return "WebhookParameter{" +
                "name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", exp='" + exp + '\'' +
                ", required=" + required +
                ", defaultValue=" + defaultValue +
                '}';
    }
}
