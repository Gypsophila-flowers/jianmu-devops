package dev.jianmu.infrastructure.worker.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务执行失败事件
 * <p>
 * 属于 infrastructure 模块 worker.event 子包，当任务执行失败时发布此事件。
 * 包含 WorkerID、触发器ID、任务ID和错误信息。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskFailedEvent {
    /** WorkerID */
    private String workerId;
    /** 触发器ID */
    private String triggerId;
    /** 任务ID */
    private String taskId;
    /** 错误信息 */
    private String errorMsg;
}
