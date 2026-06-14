package dev.jianmu.trigger.aggregate;

import java.util.List;

/**
 * Webhook 配置实体
 * <p>
 * 属于 trigger-core 模块，是触发器聚合内的 Webhook 配置值对象。
 * 定义了 Webhook 触发方式的具体配置，包括触发条件表达式、认证信息和参数列表。
 * 当外部 HTTP 请求到达时，根据 only 表达式判断是否满足触发条件。
 * </p>
 *
 * @author Ethan Liu
 */
public class Webhook {
    /** 触发条件表达式，用于判断 Webhook 请求是否满足触发条件 */
    private String only;
    /** Webhook 认证配置 */
    private WebhookAuth auth;
    /** Webhook 参数列表，定义从请求中提取参数的规则 */
    private List<WebhookParameter> param;

    /**
     * 获取触发条件表达式
     * <p>
     * only 表达式用于判断 Webhook 请求是否满足触发条件，
     * 通常基于请求负载中的字段进行匹配
     * </p>
     *
     * @return 触发条件表达式
     */
    public String getOnly() {
        return only;
    }

    /**
     * 获取 Webhook 认证配置
     *
     * @return Webhook 认证配置对象，未配置认证时为 null
     */
    public WebhookAuth getAuth() {
        return auth;
    }

    /**
     * 获取 Webhook 参数列表
     * <p>
     * 定义了从 Webhook 请求中提取的参数及其映射规则
     * </p>
     *
     * @return Webhook 参数列表
     */
    public List<WebhookParameter> getParam() {
        return param;
    }

    /**
     * Webhook 构建器
     * <p>
     * 采用建造者模式创建 Webhook 实例
     * </p>
     */
    public static final class Builder {
        /** 触发条件表达式 */
        private String only;
        /** Webhook 认证配置 */
        private WebhookAuth auth;
        /** Webhook 参数列表 */
        private List<WebhookParameter> param;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 Webhook 构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aWebhook() {
            return new Builder();
        }

        /**
         * 设置触发条件表达式
         *
         * @param only 触发条件表达式
         * @return 当前构建器实例
         */
        public Builder only(String only) {
            this.only = only;
            return this;
        }

        /**
         * 设置 Webhook 认证配置
         *
         * @param auth Webhook 认证配置对象
         * @return 当前构建器实例
         */
        public Builder auth(WebhookAuth auth) {
            this.auth = auth;
            return this;
        }

        /**
         * 设置 Webhook 参数列表
         *
         * @param param Webhook 参数列表
         * @return 当前构建器实例
         */
        public Builder param(List<WebhookParameter> param) {
            this.param = param;
            return this;
        }

        /**
         * 构建 Webhook 实例
         *
         * @return 构建完成的 Webhook 实例
         */
        public Webhook build() {
            Webhook webhook = new Webhook();
            webhook.only = this.only;
            webhook.auth = this.auth;
            webhook.param = this.param;
            return webhook;
        }
    }
}
