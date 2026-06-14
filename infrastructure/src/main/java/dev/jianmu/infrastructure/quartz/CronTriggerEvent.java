package dev.jianmu.infrastructure.quartz;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Cron 触发器事件
 * <p>
 * 属于 infrastructure 模块 quartz 子包，当 Cron 触发器触发时发布此事件。
 * 包含触发器ID，用于关联具体的触发器配置。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CronTriggerEvent {
    /** 触发器ID */
    private String triggerId;
    /** 项目ID */
    private String projectId;
    /** 关联的项目组ID */
    private String projectGroupId;
    /** Cron 表达式 */
    private String schedule;
    /** 创建时间 */
    private LocalDateTime createdTime;
}
