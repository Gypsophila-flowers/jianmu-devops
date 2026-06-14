package dev.jianmu.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Webhook URL视图对象
 * <p>
 * 属于api模块vo包，封装项目的Webhook触发URL。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "WebhookVo")
public class WebhookVo {
    /** Webhook触发URL */
    private String webhook;
}
