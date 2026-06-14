package dev.jianmu.api.vo;

import dev.jianmu.application.dsl.webhook.DslWebhookParameter;
import dev.jianmu.trigger.aggregate.WebhookAuth;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Webhook参数视图对象
 * <p>
 * 属于api模块vo包，封装Webhook触发器的参数定义、认证信息和过滤条件。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookParamVo {
    /** Webhook参数定义列表 */
    @Schema(description = "参数")
    private List<DslWebhookParameter> param;
    /** Webhook认证配置 */
    @Schema(description = "auth")
    private WebhookAuth auth;
    /** 过滤条件表达式 */
    @Schema(description = "only")
    private String only;
}
