package dev.jianmu.application.event;

import dev.jianmu.trigger.aggregate.Webhook;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Webhook触发事件
 * <p>
 * 属于application模块event包，表示Webhook触发器创建事件。
 * 当项目触发类型为WEBHOOK时发布此事件，用于创建Webhook触发器。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WebhookEvent {
    /** 项目ID */
    private String projectId;
    /** Webhook配置对象 */
    private Webhook webhook;
}
