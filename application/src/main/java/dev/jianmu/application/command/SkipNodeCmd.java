package dev.jianmu.application.command;

import lombok.Builder;
import lombok.Data;

/**
 * 跳过节点命令
 * <p>
 * 属于application模块command包，用于跳过指定的流程节点。
 * 包含触发器ID、流程引用、流程版本、节点引用和发送者信息。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Builder
public class SkipNodeCmd {
    /** 触发器ID */
    private String triggerId;
    /** 流程定义唯一引用名称 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 待跳过的节点引用 */
    private String nodeRef;
    /** 命令发送者标识 */
    private String sender;
}
