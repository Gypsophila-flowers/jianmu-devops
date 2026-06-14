package dev.jianmu.infrastructure.worker.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务执行完成事件
 * <p>
 * 属于 infrastructure 模块 worker.event 子包，当任务执行完成时发布此事件。
 * 包含 WorkerID、触发器ID、任务ID、命令状态码和结果文件路径。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskFinishedEvent {
    /** WorkerID */
    private String workerId;
    /** 触发器ID */
    private String triggerId;
    /** 任务ID */
    private String taskId;
    /** 命令执行状态码 */
    private int cmdStatusCode;
    /** 结果文件路径 */
    private String resultFile;
}
