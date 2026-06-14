package dev.jianmu.project.aggregate;

import java.time.LocalDateTime;

/**
 * 项目最近执行记录聚合根
 * <p>
 * 属于 project-core 模块，用于追踪项目关联流程的最近一次执行状态。
 * 记录了流程实例ID、序号、触发时间、开始时间、挂起时间、结束时间和执行状态等信息。
 * 所有状态变更方法均基于序号进行判断，只有更新的序号才能更新执行状态，保证数据一致性。
 * </p>
 *
 * @author Daihw
 * @create 2022/7/18 11:45 上午
 */
public class ProjectLastExecution {
    /** 流程定义引用标识 */
    private String workflowRef;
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
    private LocalDateTime endTime;
    /** 最后执行状态 */
    private String status;

    /**
     * 默认构造函数
     */
    public ProjectLastExecution() {
    }

    /**
     * 根据流程定义引用构造实例
     *
     * @param workflowRef 流程定义引用标识
     */
    public ProjectLastExecution(String workflowRef) {
        this.workflowRef = workflowRef;
    }

    /**
     * 初始化执行记录
     * <p>
     * 仅当传入的序号大于当前记录的序号时才更新，防止旧数据覆盖新数据。
     * 初始化时会清空开始时间、挂起时间和结束时间。
     * </p>
     *
     * @param workflowInstanceId 流程实例ID
     * @param serialNo           流程实例序号
     * @param occurredTime       触发时间
     * @param status             执行状态
     */
    public void init(String workflowInstanceId, int serialNo, LocalDateTime occurredTime, String status) {
        if (this.serialNo > serialNo) {
            return;
        }
        this.workflowInstanceId = workflowInstanceId;
        this.serialNo = serialNo;
        this.occurredTime = occurredTime;
        this.status = status;
        this.startTime = null;
        this.suspendedTime = null;
        this.endTime = null;
    }

    /**
     * 更新为运行中状态
     * <p>
     * 仅当传入的序号大于等于当前记录的序号时才更新。
     * </p>
     *
     * @param workflowInstanceId 流程实例ID
     * @param serialNo           流程实例序号
     * @param startTime          开始执行时间
     * @param status             执行状态
     */
    public void running(String workflowInstanceId, int serialNo, LocalDateTime startTime, String status) {
        if (this.serialNo > serialNo) {
            return;
        }
        this.workflowInstanceId = workflowInstanceId;
        this.serialNo = serialNo;
        this.startTime = startTime;
        this.status = status;
    }

    /**
     * 更新为恢复运行状态
     * <p>
     * 仅当传入的序号大于等于当前记录的序号时才更新。
     * </p>
     *
     * @param workflowInstanceId 流程实例ID
     * @param serialNo           流程实例序号
     * @param startTime          恢复后的开始执行时间
     * @param status             执行状态
     */
    public void resume(String workflowInstanceId, int serialNo, LocalDateTime startTime, String status) {
        if (this.serialNo > serialNo) {
            return;
        }
        this.workflowInstanceId = workflowInstanceId;
        this.serialNo = serialNo;
        this.startTime = startTime;
        this.status = status;
    }

    /**
     * 更新为结束状态
     * <p>
     * 仅当传入的序号大于等于当前记录的序号时才更新。
     * </p>
     *
     * @param workflowInstanceId 流程实例ID
     * @param serialNo           流程实例序号
     * @param status             执行状态
     * @param startTime          开始执行时间
     * @param endTime            结束执行时间
     */
    public void end(String workflowInstanceId, int serialNo, String status, LocalDateTime startTime, LocalDateTime endTime) {
        if (this.serialNo > serialNo) {
            return;
        }
        this.workflowInstanceId = workflowInstanceId;
        this.serialNo = serialNo;
        this.status = status;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    /**
     * 更新为挂起状态
     * <p>
     * 仅当传入的序号大于等于当前记录的序号时才更新。
     * </p>
     *
     * @param workflowInstanceId 流程实例ID
     * @param serialNo           流程实例序号
     * @param status             执行状态
     * @param suspendedTime      挂起时间
     */
    public void suspend(String workflowInstanceId, int serialNo, String status, LocalDateTime suspendedTime) {
        if (this.serialNo > serialNo) {
            return;
        }
        this.workflowInstanceId = workflowInstanceId;
        this.serialNo = serialNo;
        this.status = status;
        this.suspendedTime = suspendedTime;
    }

    /**
     * 获取流程定义引用标识
     *
     * @return 流程定义引用标识
     */
    public String getWorkflowRef() {
        return workflowRef;
    }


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
     * 获取结束执行时间
     *
     * @return 结束执行时间
     */
    public LocalDateTime getEndTime() {
        return endTime;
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
