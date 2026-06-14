package dev.jianmu.application.command;

import lombok.Builder;
import lombok.Data;

/**
 * 异步任务激活命令
 * <p>
 * 属于application模块command包，用于激活指定的异步任务实例。
 * 包含流程定义信息、触发器ID、任务引用、任务类型和乐观锁版本号。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
public class AsyncTaskActivatingCmd {
    /** 流程定义唯一引用名称 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 触发器ID */
    private String triggerId;
    /** 任务唯一引用名称 */
    private String asyncTaskRef;
    /** 任务类型 */
    private String asyncTaskType;
    /** 乐观锁版本号 */
    private int version;
}
