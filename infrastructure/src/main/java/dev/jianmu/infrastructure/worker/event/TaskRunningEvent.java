package dev.jianmu.infrastructure.worker.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务开始运行事件
 * <p>
 * 属于 infrastructure 模块 worker.event 子包，当任务开始运行时发布此事件。
 * 包含任务ID和 WorkerID。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskRunningEvent {
    /** 任务ID */
    private String taskId;
    /** WorkerID */
    private String workerId;
}
