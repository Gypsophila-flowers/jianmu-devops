package dev.jianmu.trigger.aggregate;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Webhook 认证配置实体
 * <p>
 * 属于 trigger-core 模块，是 Webhook 配置中的认证信息值对象。
 * 用于定义 Webhook 请求的认证方式，包含令牌名称和对应的密钥值。
 * 密钥值必须使用密钥表达式格式（如 ((secret.key)），以确保敏感信息不以明文存储。
 * </p>
 *
 * @author Ethan Liu
 */
public class WebhookAuth {
    /** 认证令牌名称，通常对应 HTTP 请求头中的认证字段名称 */
    private String token;
    /** 认证令牌值，必须为密钥表达式格式（如 ((secret.key))） */
    private String value;

    /**
     * 获取认证令牌名称
     * <p>
     * 通常对应 HTTP 请求头中的认证字段名称，如 Authorization
     * </p>
     *
     * @return 令牌名称
     */
    public String getToken() {
        return token;
    }

    /**
     * 获取认证令牌值
     * <p>
     * 该值为密钥表达式格式，如 ((secret.key))
     * </p>
     *
     * @return 令牌密钥表达式值
     */
    public String getValue() {
        return value;
    }

    /**
     * Webhook 认证构建器
     * <p>
     * 采用建造者模式创建 WebhookAuth 实例。
     * 设置 value 时会校验其是否为合法的密钥表达式格式。
     * </p>
     */
    public static final class Builder {
        /** 认证令牌名称 */
        private String token;
        /** 认证令牌值 */
        private String value;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 Webhook 认证构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aWebhookAuth() {
            return new Builder();
        }

        /**
         * 判断参数值是否为密钥表达式格式
         * <p>
         * 密钥表达式格式为 ((xxx.xxx))，其中 xxx 为字母、数字、下划线或连字符。
         * 如果匹配成功，返回密钥引用名称；否则返回 null。
         * </p>
         *
         * @param paramValue 待检测的参数值
         * @return 密钥引用名称，如果不是密钥表达式则返回 null
         */
        private String isSecret(String paramValue) {
            Pattern pattern = Pattern.compile("^\\(\\(([a-zA-Z0-9_-]+\\.*[a-zA-Z0-9_-]+)\\)\\)$");
            Matcher matcher = pattern.matcher(paramValue);
            if (matcher.find()) {
                return matcher.group(1);
            }
            return null;
        }

        /**
         * 设置认证令牌名称
         *
         * @param token 令牌名称
         * @return 当前构建器实例
         */
        public Builder token(String token) {
            this.token = token;
            return this;
        }

        /**
         * 设置认证令牌值
         * <p>
         * 该值必须为密钥表达式格式（如 ((secret.key))），否则将抛出 IllegalArgumentException
         * </p>
         *
         * @param value 令牌密钥表达式值
         * @return 当前构建器实例
         * @throws IllegalArgumentException 如果 value 不是密钥表达式格式
         */
        public Builder value(String value) {
            var secret = this.isSecret(value);
            if (secret == null) {
                throw new IllegalArgumentException("Token value必须使用密钥表达式类型：" + value);
            }
            this.value = value;
            return this;
        }

        /**
         * 构建 Webhook 认证实例
         *
         * @return 构建完成的 WebhookAuth 实例
         */
        public WebhookAuth build() {
            WebhookAuth webhookAuth = new WebhookAuth();
            webhookAuth.token = this.token;
            webhookAuth.value = this.value;
            return webhookAuth;
        }
    }

    /**
     * 返回 Webhook 认证配置的字符串表示
     *
     * @return 包含令牌名称和值的字符串表示
     */
    @Override
    public String toString() {
        return "WebhookAuth{" +
                "token='" + token + '\'' +
                ", value='" + value + '\'' +
                '}';
    }
}
