package dev.jianmu.workflow.aggregate.process;

import dev.jianmu.workflow.aggregate.AggregateRoot;
import dev.jianmu.workflow.event.process.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 流程运行实例聚合根，属于 workflow-core 模块流程运行聚合。
 * <p>
 * 表示流程定义的一次运行实例，管理流程的生命周期状态（初始化、运行、挂起、终止、结束）。
 * 通过领域事件驱动状态变更，支持流程的启动、挂起、恢复、终止和结束等操作。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class WorkflowInstance extends AggregateRoot {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(WorkflowInstance.class);

    /** 流程实例ID */
    private String id;
    /** 执行顺序号 */
    private int serialNo;
    /** 触发器ID */
    private String triggerId;
    /** 触发器类型 */
    private String triggerType;
    /** 显示名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 运行模式，默认为AUTO */
    private RunMode runMode = RunMode.AUTO;
    /** 运行状态，默认为INIT */
    private ProcessStatus status = ProcessStatus.INIT;
    /** 流程定义唯一引用名称 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 创建时间 */
    private final LocalDateTime createTime = LocalDateTime.now();
    /** 触发时间 */
    private LocalDateTime occurredTime;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 挂起时间 */
    private LocalDateTime suspendedTime;
    /** 结束时间 */
    private LocalDateTime endTime;

    private WorkflowInstance() {
    }

    /**
     * 判断流程实例是否处于运行状态（INIT、RUNNING或SUSPENDED）。
     *
     * @return 若处于运行状态返回true，否则返回false
     */
    public boolean isRunning() {
        return (this.status == ProcessStatus.INIT || this.status == ProcessStatus.RUNNING || this.status == ProcessStatus.SUSPENDED);
    }

    /**
     * 检查流程实例状态，若不在运行状态则发布流程未运行事件。
     */
    public void statusCheck() {
        if (this.isRunning()) {
            return;
        }
        var processNotRunningEvent = ProcessNotRunningEvent.Builder.aProcessNotRunningEvent()
                .triggerId(triggerId)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .build();
        this.raiseEvent(processNotRunningEvent);
    }

    /**
     * 初始化流程实例，设置状态为INIT并发布流程初始化事件。
     *
     * @param occurredTime 流程触发时间
     * @throws RuntimeException 若流程实例已终止或结束
     */
    public void init(LocalDateTime occurredTime) {
        if (!this.isRunning()) {
            throw new RuntimeException("流程实例已终止或结束，无法初始化");
        }
        this.status = ProcessStatus.INIT;
        this.occurredTime = occurredTime;
        var processStartedEvent = ProcessInitializedEvent.Builder.aProcessInitializedEvent()
                .triggerId(triggerId)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .workflowInstanceId(this.id)
                .build();
        this.raiseEvent(processStartedEvent);
    }

    /**
     * 开始执行流程实例，设置状态为RUNNING并发布流程开始运行事件。
     *
     * @throws RuntimeException 若流程实例已终止或结束
     */
    public void start() {
        if (!this.isRunning()) {
            throw new RuntimeException("流程实例已终止或结束，无法启动");
        }
        this.status = ProcessStatus.RUNNING;
        this.startTime = LocalDateTime.now();
        var processStartedEvent = ProcessStartedEvent.Builder.aProcessStartedEvent()
                .triggerId(triggerId)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .workflowInstanceId(this.id)
                .build();
        this.raiseEvent(processStartedEvent);
    }

    /**
     * 挂起流程实例。
     * <p>
     * 若流程已被终止，则发布流程终止事件；否则设置状态为SUSPENDED并发布流程挂起事件。
     * </p>
     */
    public void suspend() {
        if (this.status == ProcessStatus.TERMINATED) {
            var processTerminatedEvent = ProcessTerminatedEvent.Builder.aProcessTerminatedEvent()
                .triggerId(triggerId)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .workflowInstanceId(this.id)
                .build();
            this.raiseEvent(processTerminatedEvent);
            logger.info("publish ProcessTerminatedEvent for task suspend: {}", processTerminatedEvent);
        }else {
            this.status = ProcessStatus.SUSPENDED;
            this.suspendedTime = LocalDateTime.now();
            var processSuspendedEvent = ProcessSuspendedEvent.Builder.aProcessSuspendedEvent()
                .triggerId(triggerId)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .workflowInstanceId(this.id)
                .build();
            this.raiseEvent(processSuspendedEvent);
        }
    }

    /**
     * 恢复挂起的流程实例，设置状态为RUNNING并发布流程运行事件。
     *
     * @throws RuntimeException 若流程实例未处于挂起状态
     */
    public void resume() {
        if (this.status != ProcessStatus.SUSPENDED) {
            throw new RuntimeException("流程实例未挂起，无法恢复");
        }
        this.status = ProcessStatus.RUNNING;
        var processRunningEvent = ProcessRunningEvent.Builder.aProcessRunningEvent()
                .triggerId(triggerId)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .workflowInstanceId(this.id)
                .build();
        this.raiseEvent(processRunningEvent);
    }

    /**
     * 在Start任务中终止流程实例，直接设置状态为TERMINATED。
     */
    public void terminateInStart() {
        this.status = ProcessStatus.TERMINATED;
        this.endTime = LocalDateTime.now();
    }

    /**
     * 终止流程实例，设置状态为TERMINATED并发布流程终止事件。
     *
     * @throws RuntimeException 若流程实例已结束
     */
    public void terminate() {
        if (this.status == ProcessStatus.FINISHED) {
            throw new RuntimeException("流程实例已结束，无法终止");
        }
        this.status = ProcessStatus.TERMINATED;
        this.endTime = LocalDateTime.now();
        var processTerminatedEvent = ProcessTerminatedEvent.Builder.aProcessTerminatedEvent()
                .triggerId(triggerId)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .workflowInstanceId(this.id)
                .build();
        this.raiseEvent(processTerminatedEvent);
    }

    /**
     * 结束流程实例，设置状态为FINISHED并发布流程结束事件。
     *
     * @throws RuntimeException 若流程实例已终止
     */
    public void end() {
        if (this.status == ProcessStatus.TERMINATED) {
            throw new RuntimeException("流程实例已终止，无法结束");
        }
        this.status = ProcessStatus.FINISHED;
        this.endTime = LocalDateTime.now();
        var processEndedEvent = ProcessEndedEvent.Builder.aProcessEndedEvent()
                .triggerId(triggerId)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .workflowInstanceId(this.id)
                .build();
        this.raiseEvent(processEndedEvent);
    }

    /**
     * 获取流程实例ID。
     *
     * @return 流程实例ID
     */
    public String getId() {
        return id;
    }

    /**
     * 获取执行顺序号。
     *
     * @return 执行顺序号
     */
    public int getSerialNo() {
        return serialNo;
    }

    /**
     * 获取触发器ID。
     *
     * @return 触发器ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取触发器类型。
     *
     * @return 触发器类型
     */
    public String getTriggerType() {
        return triggerType;
    }

    /**
     * 获取流程实例显示名称。
     *
     * @return 显示名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取流程实例描述。
     *
     * @return 描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取运行模式。
     *
     * @return 运行模式
     */
    public RunMode getRunMode() {
        return runMode;
    }

    /**
     * 获取流程运行状态。
     *
     * @return 流程运行状态
     */
    public ProcessStatus getStatus() {
        return status;
    }

    /**
     * 获取流程定义唯一引用名称。
     *
     * @return 流程定义引用名称
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 获取流程定义版本。
     *
     * @return 流程定义版本
     */
    public String getWorkflowVersion() {
        return workflowVersion;
    }

    /**
     * 获取创建时间。
     *
     * @return 创建时间
     */
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    /**
     * 获取开始运行时间。
     *
     * @return 开始运行时间
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * 获取挂起时间。
     *
     * @return 挂起时间
     */
    public LocalDateTime getSuspendedTime() {
        return suspendedTime;
    }

    /**
     * 获取结束时间。
     *
     * @return 结束时间
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * WorkflowInstance构建器，使用Builder模式创建WorkflowInstance实例。
     */
    public static final class Builder {
        /** 流程实例ID，默认使用UUID */
        private String id = UUID.randomUUID().toString().replace("-", "");
        /** 执行顺序号 */
        private int serialNo;
        /** 触发器ID */
        private String triggerId;
        /** 触发器类型 */
        private String triggerType;
        /** 显示名称 */
        private String name;
        /** 描述 */
        private String description;
        /** 流程定义唯一引用名称 */
        private String workflowRef;
        /** 流程定义版本 */
        private String workflowVersion;

        private Builder() {
        }

        /**
         * 创建WorkflowInstance构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aWorkflowInstance() {
            return new Builder();
        }

        /**
         * 设置执行顺序号。
         *
         * @param serialNo 执行顺序号
         * @return 构建器实例
         */
        public Builder serialNo(int serialNo) {
            this.serialNo = serialNo;
            return this;
        }

        /**
         * 设置触发器ID。
         *
         * @param triggerId 触发器ID
         * @return 构建器实例
         */
        public Builder triggerId(String triggerId) {
            this.triggerId = triggerId;
            return this;
        }

        /**
         * 设置触发器类型。
         *
         * @param triggerType 触发器类型
         * @return 构建器实例
         */
        public Builder triggerType(String triggerType) {
            this.triggerType = triggerType;
            return this;
        }

        /**
         * 设置显示名称。
         *
         * @param name 显示名称
         * @return 构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置描述。
         *
         * @param description 描述
         * @return 构建器实例
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 设置流程定义唯一引用名称。
         *
         * @param workflowRef 流程定义引用名称
         * @return 构建器实例
         */
        public Builder workflowRef(String workflowRef) {
            this.workflowRef = workflowRef;
            return this;
        }

        /**
         * 设置流程定义版本。
         *
         * @param workflowVersion 流程定义版本
         * @return 构建器实例
         */
        public Builder workflowVersion(String workflowVersion) {
            this.workflowVersion = workflowVersion;
            return this;
        }

        /**
         * 构建WorkflowInstance实例。
         *
         * @return 构建完成的WorkflowInstance实例
         */
        public WorkflowInstance build() {
            WorkflowInstance workflowInstance = new WorkflowInstance();
            workflowInstance.workflowVersion = this.workflowVersion;
            workflowInstance.serialNo = this.serialNo;
            workflowInstance.triggerId = this.triggerId;
            workflowInstance.triggerType = this.triggerType;
            workflowInstance.name = this.name;
            workflowInstance.description = this.description;
            workflowInstance.id = this.id;
            workflowInstance.workflowRef = this.workflowRef;
            return workflowInstance;
        }
    }
}
