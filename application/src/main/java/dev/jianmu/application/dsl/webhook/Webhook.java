package dev.jianmu.application.dsl.webhook;

import dev.jianmu.trigger.aggregate.WebhookAuth;
import lombok.Getter;

import java.util.List;

/**
 * Webhook触发器配置
 * <p>
 * 属于application模块dsl/webhook包，表示Webhook触发器的完整配置信息。
 * 包含参数列表、认证配置和Only匹配表达式。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
public class Webhook {
    /** Webhook参数列表 */
    private List<DslWebhookParameter> param;
    /** Webhook认证配置 */
    private WebhookAuth auth;
    /** Only匹配表达式 */
    private String only;
}
