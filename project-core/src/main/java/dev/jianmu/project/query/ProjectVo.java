package dev.jianmu.project.query;

import dev.jianmu.project.aggregate.Project;

import java.time.LocalDateTime;

/**
 * 项目视图对象
 * <p>
 * 属于 project-core 模块，继承自 Project 聚合根，用于查询场景下的数据展示。
 * 在项目基础信息之上扩展了最近一次执行的详细信息，包括流程实例ID、序号、
 * 触发时间、开始时间、挂起时间、最后执行时间和执行状态等。
 * </p>
 */
public class ProjectVo extends Project {
    /** 流程实例ID */
    private String workflowInstanceId;
    /** 流程实例序号 */
    private int serialNo;
    /** 触发时间 */
    private LocalDateTime occurredTime;
    /** 开始执行时间 */
    private LocalDateTime startTime;
    /** 挂起时间 */
    private LocalDateTime suspendedTime;
    /** 最后执行时间 */
    private LocalDateTime latestTime;
    /** 最后执行状态 */
    private String status;

    /**
     * 获取流程实例ID
     *
     * @return 流程实例唯一标识
     */
    public String getWorkflowInstanceId() {
        return workflowInstanceId;
    }

    /**
     * 获取流程实例序号
     *
     * @return 流程实例序号
     */
    public int getSerialNo() {
        return serialNo;
    }

    /**
     * 获取触发时间
     *
     * @return 触发时间
     */
    public LocalDateTime getOccurredTime() {
        return occurredTime;
    }

    /**
     * 获取开始执行时间
     *
     * @return 开始执行时间
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * 获取挂起时间
     *
     * @return 挂起时间
     */
    public LocalDateTime getSuspendedTime() {
        return suspendedTime;
    }

    /**
     * 获取最后执行时间
     *
     * @return 最后执行时间
     */
    public LocalDateTime getLatestTime() {
        return latestTime;
    }

    /**
     * 获取最后执行状态
     *
     * @return 执行状态字符串
     */
    public String getStatus() {
        return status;
    }
}
