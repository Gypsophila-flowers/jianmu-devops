package dev.jianmu.application.command;

import lombok.Builder;
import lombok.Data;

/**
 * 节点激活命令
 * <p>
 * 属于application模块command包，用于指定需要激活的流程节点。
 * 包含触发器ID、流程引用、流程版本、节点引用和发送者信息。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
public class ActivateNodeCmd {
    /** 触发器ID */
    private String triggerId;
    /** 流程定义唯一引用名称 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 待激活的节点引用 */
    private String nodeRef;
    /** 命令发送者标识 */
    private String sender;
}
