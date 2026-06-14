package dev.jianmu.application.command;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 流程启动命令
 * <p>
 * 属于application模块command包，用于启动流程实例。
 * 包含触发器ID、流程引用、流程版本、触发类型和发生时间。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
public class WorkflowStartCmd {
    /** 触发器ID */
    private String triggerId;
    /** 流程定义唯一引用名称 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 触发类型 */
    private String triggerType;
    /** 触发发生时间 */
    private LocalDateTime occurredTime;
}
