package dev.jianmu.application.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 手动触发事件
 * <p>
 * 属于application模块event包，表示手动触发器创建事件。
 * 当项目触发类型为MANUAL时发布此事件，用于删除已有的Cron或Webhook触发器。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ManualEvent {
    /** 项目ID */
    private String projectId;
}
