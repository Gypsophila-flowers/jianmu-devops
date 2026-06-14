package dev.jianmu.api.vo;

import dev.jianmu.trigger.aggregate.WebhookAuth;
import dev.jianmu.trigger.aggregate.WebhookParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 触发器定义视图对象
 * <p>
 * 属于api模块vo包，封装Webhook触发器的完整定义信息，
 * 包括参数列表、认证配置、过滤条件和最近请求ID。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "触发器定义Vo")
public class TriggerDefinitionVo {
    /** Webhook参数列表 */
    @Schema(description = "webhook参数")
    private List<WebhookParameter> params;

    /** Webhook认证配置 */
    @Schema(description = "auth")
    private WebhookAuth auth;

    /** 过滤条件表达式 */
    @Schema(description = "only")
    private String only;

    /** 最近一次Webhook请求ID */
    @Schema(description = "最近请求ID")
    private String latestWebRequestId;
}
