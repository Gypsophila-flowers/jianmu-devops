package dev.jianmu.api.vo;

import dev.jianmu.workflow.aggregate.definition.TaskCache;
import dev.jianmu.workflow.aggregate.process.FailureMode;
import dev.jianmu.workflow.aggregate.process.TaskStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 异步任务实例视图对象
 * <p>
 * 属于api模块vo包，封装异步任务实例的详细信息，包括触发器ID、流程定义信息、
 * 运行状态、错误处理模式、任务定义引用和任务缓存等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "异步任务实例Vo")
public class AsyncTaskInstanceVo {
    /** 异步任务实例ID */
    private String id;
    /** 触发器ID */
    private String triggerId;
    /** 流程定义引用 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 流程实例ID */
    private String workflowInstanceId;
    /** 任务名称 */
    private String name;
    /** 任务描述 */
    private String description;
    /** 任务状态 */
    private TaskStatus status;
    /** 失败处理模式 */
    private FailureMode failureMode = FailureMode.SUSPEND;
    /** 异步任务引用 */
    private String asyncTaskRef;
    /** 异步任务类型 */
    private String asyncTaskType;
    /** 执行序号 */
    private int serialNo;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 任务缓存列表 */
    private List<TaskCache> taskCaches;
}
