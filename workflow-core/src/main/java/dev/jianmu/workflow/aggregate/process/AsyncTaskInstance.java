package dev.jianmu.workflow.aggregate.process;

import dev.jianmu.workflow.aggregate.AggregateRoot;
import dev.jianmu.workflow.event.process.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 异步任务执行实例聚合根，属于 workflow-core 模块流程运行聚合。
 * <p>
 * 表示流程中异步任务节点的一次执行实例，管理任务的生命周期状态
 * （INIT、WAITING、RUNNING、SUSPENDED、SKIPPED、FAILED、IGNORED、SUCCEEDED）。
 * 支持任务的激活、运行、挂起、忽略、成功、失败、跳过和中止等操作，
 * 通过领域事件驱动状态变更。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class AsyncTaskInstance extends AggregateRoot {
    /** 任务实例ID */
    private String id;
    /** 触发器ID */
    private String triggerId;
    /** 流程定义唯一引用名称 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 流程实例ID */
    private String workflowInstanceId;
    /** 显示名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 运行状态，默认为INIT */
    private TaskStatus status = TaskStatus.INIT;
    /** 错误处理模式，默认为SUSPEND */
    private FailureMode failureMode = FailureMode.SUSPEND;
    /** 任务定义唯一引用名称 */
    private String asyncTaskRef;
    /** 任务定义类型 */
    private String asyncTaskType;
    /** 完成次数计数，从0开始 */
    private int serialNo;
    /** 下一个要触发的节点 */
    private String nextTarget;
    /** 激活时间 */
    private LocalDateTime activatingTime = LocalDateTime.now();
    /** 开始运行时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 乐观锁版本号 */
    private int version;

    /**
     * 判断给定引用是否为当前任务的下一个目标节点。
     *
     * @param ref 节点引用名称
     * @return 若为下一个目标节点返回true，否则返回false
     */
    public boolean isNextTarget(String ref) {
        if (nextTarget == null) {
            return false;
        }
        return nextTarget.equals(ref);
    }

    /**
     * 激活任务，递增版本号并发布任务激活事件。
     */
    public void activating() {
        this.version++;
        this.activatingTime = LocalDateTime.now();
        TaskActivatingEvent taskActivatingEvent = TaskActivatingEvent.Builder.aTaskActivatingEvent()
                .nodeRef(this.asyncTaskRef)
                .triggerId(this.triggerId)
                .workflowInstanceId(this.workflowInstanceId)
                .asyncTaskInstanceId(this.id)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .nodeType(this.asyncTaskType)
                .build();
        this.raiseEvent(taskActivatingEvent);
    }

    /**
     * 将任务设置为等待状态。
     */
    public void waiting() {
        this.status = TaskStatus.WAITING;
        this.startTime = null;
        this.endTime = null;
    }

    /**
     * 将任务设置为运行状态，并发布任务运行事件。
     */
    public void run() {
        this.status = TaskStatus.RUNNING;
        this.startTime = LocalDateTime.now();
        this.endTime = null;
        this.raiseEvent(
                TaskRunningEvent.Builder.aTaskRunningEvent()
                        .nodeRef(this.asyncTaskRef)
                        .triggerId(this.triggerId)
                        .workflowInstanceId(this.workflowInstanceId)
                        .asyncTaskInstanceId(this.id)
                        .workflowRef(this.workflowRef)
                        .workflowVersion(this.workflowVersion)
                        .nodeType(this.asyncTaskType)
                        .build()
        );
    }

    /**
     * 重试挂起的任务，递增版本号并发布任务重试事件。
     *
     * @throws RuntimeException 若任务不处于挂起状态
     */
    public void retry() {
        if (this.status != TaskStatus.SUSPENDED) {
            throw new RuntimeException("非挂起状态的任务不能重试");
        }
        this.version++;
        this.activatingTime = LocalDateTime.now();
        var taskRetryEvent = TaskRetryEvent.Builder.aTaskRetryEvent()
                .nodeRef(this.asyncTaskRef)
                .triggerId(this.triggerId)
                .workflowInstanceId(this.workflowInstanceId)
                .asyncTaskInstanceId(this.id)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .nodeType(this.asyncTaskType)
                .build();
        this.raiseEvent(taskRetryEvent);
    }

    /**
     * 根据错误处理模式停止任务，IGNORE模式执行忽略，SUSPEND模式执行挂起。
     */
    public void stop() {
        switch (this.failureMode) {
            case IGNORE:
                this.ignore();
                return;
            case SUSPEND:
                this.suspend();
                return;
            default:
                throw new RuntimeException("未知错误处理模式");
        }
    }

    /**
     * 强制忽略挂起的任务。
     *
     * @throws RuntimeException 若任务不处于挂起状态
     */
    public void doIgnore() {
        if (this.status != TaskStatus.SUSPENDED) {
            throw new RuntimeException("当前任务不能忽略");
        }
        this.ignore();
    }

    /**
     * 挂起任务，设置状态为SUSPENDED并发布任务挂起事件。
     */
    private void suspend() {
        this.status = TaskStatus.SUSPENDED;
        // 发布任务执行失败事件
        this.raiseEvent(
                TaskSuspendedEvent.Builder.aTaskSuspendedEvent()
                        .nodeRef(this.asyncTaskRef)
                        .triggerId(this.triggerId)
                        .workflowInstanceId(this.workflowInstanceId)
                        .asyncTaskInstanceId(this.id)
                        .workflowRef(this.workflowRef)
                        .workflowVersion(this.workflowVersion)
                        .nodeType(this.asyncTaskType)
                        .build()
        );
    }

    /**
     * 忽略任务，设置状态为IGNORED并发布任务忽略事件。
     */
    private void ignore() {
        this.status = TaskStatus.IGNORED;
        this.endTime = LocalDateTime.now();
        this.serialNo++;
        // 发布任务忽略事件
        this.raiseEvent(
                TaskIgnoredEvent.Builder.aTaskIgnoredEvent()
                        .nodeRef(this.asyncTaskRef)
                        .triggerId(this.triggerId)
                        .workflowInstanceId(this.workflowInstanceId)
                        .asyncTaskInstanceId(this.id)
                        .workflowRef(this.workflowRef)
                        .workflowVersion(this.workflowVersion)
                        .nodeType(this.asyncTaskType)
                        .build()
        );
    }

    /**
     * 将任务设置为成功状态并发布任务成功事件。
     */
    public void succeed() {
        this.status = TaskStatus.SUCCEEDED;
        this.endTime = LocalDateTime.now();
        this.serialNo++;
        // 发布任务执行成功事件
        this.raiseEvent(
                TaskSucceededEvent.Builder.aTaskSucceededEvent()
                        .nodeRef(this.asyncTaskRef)
                        .triggerId(this.triggerId)
                        .workflowInstanceId(this.workflowInstanceId)
                        .asyncTaskInstanceId(this.id)
                        .workflowRef(this.workflowRef)
                        .workflowVersion(this.workflowVersion)
                        .nodeType(this.asyncTaskType)
                        .build()
        );
    }

    /**
     * 将任务设置为成功状态，设置下一个目标节点并发布任务成功事件。
     *
     * @param nextTarget 下一个要触发的节点引用名称
     */
    public void succeed(String nextTarget) {
        this.version++;
        this.nextTarget = nextTarget;
        this.endTime = LocalDateTime.now();
        this.serialNo++;
        this.status = TaskStatus.SUCCEEDED;
        // 发布任务执行成功事件
        this.raiseEvent(
                TaskSucceededEvent.Builder.aTaskSucceededEvent()
                        .nodeRef(this.asyncTaskRef)
                        .triggerId(this.triggerId)
                        .workflowInstanceId(this.workflowInstanceId)
                        .asyncTaskInstanceId(this.id)
                        .workflowRef(this.workflowRef)
                        .workflowVersion(this.workflowVersion)
                        .nodeType(this.asyncTaskType)
                        .build()
        );
    }

    /**
     * 将任务设置为失败状态并发布任务失败事件。
     */
    public void fail() {
        this.status = TaskStatus.FAILED;
        this.endTime = LocalDateTime.now();
        // 发布任务执行失败事件
        this.raiseEvent(
                TaskFailedEvent.Builder.aTaskFailedEvent()
                        .nodeRef(this.asyncTaskRef)
                        .triggerId(this.triggerId)
                        .workflowInstanceId(this.workflowInstanceId)
                        .asyncTaskInstanceId(this.id)
                        .workflowRef(this.workflowRef)
                        .workflowVersion(this.workflowVersion)
                        .nodeType(this.asyncTaskType)
                        .build()
        );
    }

    /**
     * 跳过任务，设置状态为SKIPPED。
     */
    public void skip() {
        this.version++;
        this.status = TaskStatus.SKIPPED;
        this.startTime = LocalDateTime.now();
        this.activatingTime = LocalDateTime.now();
        this.endTime = LocalDateTime.now();
        this.serialNo++;
    }

    /**
     * 中止任务执行，发布任务中止事件。
     */
    public void terminate() {
        // 发布任务中止事件
        TaskTerminatingEvent terminatingEvent = TaskTerminatingEvent.Builder.aTaskTerminatingEvent()
                .nodeRef(this.asyncTaskRef)
                .triggerId(triggerId)
                .workflowInstanceId(this.workflowInstanceId)
                .asyncTaskInstanceId(this.id)
                .workflowRef(this.workflowRef)
                .workflowVersion(this.workflowVersion)
                .nodeType(this.asyncTaskType)
                .build();
        this.raiseEvent(terminatingEvent);
    }

    /**
     * 获取任务实例ID。
     *
     * @return 任务实例ID
     */
    public String getId() {
        return id;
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
     * 获取流程实例ID。
     *
     * @return 流程实例ID
     */
    public String getWorkflowInstanceId() {
        return workflowInstanceId;
    }

    /**
     * 获取任务显示名称。
     *
     * @return 显示名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取任务描述。
     *
     * @return 描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取任务运行状态。
     *
     * @return 任务运行状态
     */
    public TaskStatus getStatus() {
        return status;
    }

    /**
     * 获取错误处理模式。
     *
     * @return 错误处理模式
     */
    public FailureMode getFailureMode() {
        return failureMode;
    }

    /**
     * 获取任务定义唯一引用名称。
     *
     * @return 任务定义引用名称
     */
    public String getAsyncTaskRef() {
        return asyncTaskRef;
    }

    /**
     * 获取任务定义类型。
     *
     * @return 任务定义类型
     */
    public String getAsyncTaskType() {
        return asyncTaskType;
    }

    /**
     * 获取完成次数计数。
     *
     * @return 完成次数
     */
    public int getSerialNo() {
        return serialNo;
    }

    /**
     * 获取下一个要触发的节点引用。
     *
     * @return 下一个目标节点引用，可能为null
     */
    public String getNextTarget() {
        return nextTarget;
    }

    /**
     * 获取激活时间。
     *
     * @return 激活时间
     */
    public LocalDateTime getActivatingTime() {
        return activatingTime;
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
     * 获取结束时间。
     *
     * @return 结束时间
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * 获取乐观锁版本号。
     *
     * @return 版本号
     */
    public int getVersion() {
        return version;
    }

    /**
     * AsyncTaskInstance构建器，使用Builder模式创建AsyncTaskInstance实例。
     */
    public static final class Builder {
        /** 任务实例ID，默认使用UUID */
        private final String id = UUID.randomUUID().toString().replace("-", "");
        /** 触发器ID */
        private String triggerId;
        /** 流程定义唯一引用名称 */
        private String workflowRef;
        /** 流程定义版本 */
        private String workflowVersion;
        /** 流程实例ID */
        private String workflowInstanceId;
        /** 显示名称 */
        private String name;
        /** 描述 */
        private String description;
        /** 任务定义唯一引用名称 */
        private String asyncTaskRef;
        /** 任务定义类型 */
        private String asyncTaskType;
        /** 错误处理模式，默认为SUSPEND */
        private FailureMode failureMode = FailureMode.SUSPEND;

        private Builder() {
        }

        /**
         * 创建AsyncTaskInstance构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder anAsyncTaskInstance() {
            return new Builder();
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
         * 设置流程实例ID。
         *
         * @param workflowInstanceId 流程实例ID
         * @return 构建器实例
         */
        public Builder workflowInstanceId(String workflowInstanceId) {
            this.workflowInstanceId = workflowInstanceId;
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
         * 设置任务定义唯一引用名称。
         *
         * @param asyncTaskRef 任务定义引用名称
         * @return 构建器实例
         */
        public Builder asyncTaskRef(String asyncTaskRef) {
            this.asyncTaskRef = asyncTaskRef;
            return this;
        }

        /**
         * 设置任务定义类型。
         *
         * @param asyncTaskType 任务定义类型
         * @return 构建器实例
         */
        public Builder asyncTaskType(String asyncTaskType) {
            this.asyncTaskType = asyncTaskType;
            return this;
        }

        /**
         * 设置错误处理模式。
         *
         * @param failureMode 错误处理模式
         * @return 构建器实例
         */
        public Builder failureMode(FailureMode failureMode) {
            this.failureMode = failureMode;
            return this;
        }

        /**
         * 构建AsyncTaskInstance实例。
         *
         * @return 构建完成的AsyncTaskInstance实例
         */
        public AsyncTaskInstance build() {
            AsyncTaskInstance asyncTaskInstance = new AsyncTaskInstance();
            asyncTaskInstance.id = this.id;
            asyncTaskInstance.description = this.description == null ? "" : this.description;
            asyncTaskInstance.triggerId = this.triggerId;
            asyncTaskInstance.workflowRef = this.workflowRef;
            asyncTaskInstance.workflowVersion = this.workflowVersion;
            asyncTaskInstance.workflowInstanceId = this.workflowInstanceId;
            asyncTaskInstance.name = this.name;
            asyncTaskInstance.asyncTaskRef = this.asyncTaskRef;
            asyncTaskInstance.asyncTaskType = this.asyncTaskType;
            asyncTaskInstance.failureMode = this.failureMode;
            // 执行次数计数，从0开始
            asyncTaskInstance.serialNo = 0;
            return asyncTaskInstance;
        }
    }
}
