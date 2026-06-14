package dev.jianmu.application.command;

import lombok.Builder;
import lombok.Data;

/**
 * 任务激活命令
 * <p>
 * 属于application模块command包，用于激活指定的任务实例。
 * 包含流程定义信息、流程实例ID、触发器ID、异步任务实例ID、节点引用和节点类型。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
public class TaskActivatingCmd {
    /** 流程定义唯一引用名称 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 流程实例ID */
    private String workflowInstanceId;
    /** 触发器ID */
    private String triggerId;
    /** 异步任务实例ID */
    private String asyncTaskInstanceId;
    /** 节点唯一引用名称 */
    private String nodeRef;
    /** 节点类型 */
    private String nodeType;
}
