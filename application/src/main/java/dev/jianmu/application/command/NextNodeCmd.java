package dev.jianmu.application.command;

import lombok.Builder;
import lombok.Data;

/**
 * 激活下游节点命令
 * <p>
 * 属于application模块command包，用于激活当前节点的下游节点。
 * 包含触发器ID、流程引用、流程版本和当前节点引用。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
public class NextNodeCmd {
    /** 触发器ID */
    private String triggerId;
    /** 流程定义唯一引用名称 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 当前节点引用 */
    private String nodeRef;
}
