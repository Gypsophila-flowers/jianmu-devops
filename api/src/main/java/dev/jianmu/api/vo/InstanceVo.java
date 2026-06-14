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
 * 属于api模块vo包，封装流程实例的基本展示信息，包括执行序号、
 * 流程定义信息、时间、状态和最新任务状态等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "流程实例VO")
public class InstanceVo {
    /** 流程实例ID */
    private String id;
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
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 流程状态 */
    private ProcessStatus status;
    /** 最新任务状态 */
    private String latestTaskStatus;
}
