package dev.jianmu.api.vo;

import dev.jianmu.workflow.aggregate.definition.TaskCache;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务实例视图对象
 * <p>
 * 属于api模块vo包，封装任务实例的详细信息，包括实例ID、业务ID、
 * 节点名称、定义Key、执行时间、状态和任务缓存等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "任务实例Vo")
public class TaskInstanceVo {
    /** 任务状态枚举 */
    public enum Status {
        /** 初始化 */
        INIT,
        /** 等待中 */
        WAITING,
        /** 运行中 */
        RUNNING,
        /** 已挂起 */
        SUSPENDED,
        /** 已跳过 */
        SKIPPED,
        /** 执行失败 */
        FAILED,
        /** 已忽略 */
        IGNORED,
        /** 执行成功 */
        SUCCEEDED,
    }

    /** 任务实例ID */
    private String instanceId;
    /** 业务ID */
    private String businessId;
    /** 节点名称 */
    private String nodeName;
    /** 节点定义Key */
    private String defKey;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 任务状态 */
    private Status status;
    /** 任务缓存列表 */
    private List<TaskCache> taskCaches;
}
