package dev.jianmu.application.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Cron定时触发事件
 * <p>
 * 属于application模块event包，表示Cron定时触发器创建事件。
 * 当项目触发类型为CRON时发布此事件，用于创建Cron调度任务。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CronEvent {
    /** 项目ID */
    private String projectId;
    /** Cron调度表达式 */
    private String schedule;
}
