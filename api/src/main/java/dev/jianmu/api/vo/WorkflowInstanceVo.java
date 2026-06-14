package dev.jianmu.api.vo;

import dev.jianmu.workflow.aggregate.process.ProcessStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 流程实例视图对象
 * <p>
 * 属于api模块vo包，封装流程实例的展示信息，包括触发器信息、
 * 执行序号、流程定义信息、时间和状态等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "流程实例VO")
public class WorkflowInstanceVo {
    /** 流程实例ID */
    private String id;
    /** 触发器ID */
    private String triggerId;
    /** 触发类型 */
    private String triggerType;
    /** 执行序号 */
    private int serialNo;
    /** 流程名称 */
    private String name;
    /** 流程定义引用 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 流程描述 */
    private String description;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 挂起时间 */
    private LocalDateTime suspendedTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 流程状态 */
    private ProcessStatus status;
}
