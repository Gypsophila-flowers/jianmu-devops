package dev.jianmu.application.dsl;

import dev.jianmu.trigger.aggregate.WebhookAuth;
import dev.jianmu.trigger.aggregate.WebhookParameter;
import lombok.*;

import java.util.List;

/**
 * Webhook触发器DSL定义
 * <p>
 * 属于application模块dsl包，表示DSL中Webhook触发器的配置信息。
 * 包含Webhook参数列表、认证配置和Only匹配表达式。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Webhook {
    /** Webhook参数列表 */
    private List<WebhookParameter> param;
    /** Webhook认证配置 */
    private WebhookAuth auth;
    /** Only匹配表达式 */
    private String only;
}
