package dev.jianmu.task.aggregate;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 任务实例聚合根，属于 task-core 模块。
 * <p>
 * 核心聚合根，表示一个具体的任务执行实例。包含任务定义信息、流程上下文信息、
 * 执行状态、时间记录和Worker分配等。支持状态流转（初始化→等待→运行→成功/失败），
 * 并提供Volume和Cache相关的判断方法。继承自 {@link AggregateRoot}，
 * 可通过领域事件机制发布状态变更事件。
 * </p>
 *
 * @author Ethan Liu
 */
public class TaskInstance extends AggregateRoot {
    /** 任务实例ID */
    private String id;
    /** 执行顺序号 */
    private int serialNo;
    /** 任务定义Key，表示任务定义类型 */
    private String defKey;
    /** 节点定义快照信息 */
    private NodeInfo nodeInfo;
    /** 流程定义上下文中的AsyncTask唯一标识 */
    private String asyncTaskRef;
    /** 流程定义引用 */
    private String workflowRef;
    /** 流程定义版本 */
    private String workflowVersion;
    /** 外部业务ID，必须唯一 */
    private String businessId;
    /** 外部触发ID，流程实例唯一 */
    private String triggerId;
    /** 任务开始时间，创建时自动设置为当前时间 */
    private final LocalDateTime startTime = LocalDateTime.now();
    /** 任务结束时间 */
    private LocalDateTime endTime;
    /** 任务运行状态，默认为初始化状态 */
    private InstanceStatus status = InstanceStatus.INIT;
    /** 执行该任务的Worker ID */
    private String workerId;
    /** 任务版本号，用于乐观锁 */
    private int version;

    /**
     * 私有构造器，限制外部直接实例化，需通过 Builder 创建
     */
    private TaskInstance() {
    }

    /**
     * 将任务实例状态设置为等待中（WAITING）
     */
    public void waiting() {
        this.status = InstanceStatus.WAITING;
    }

    /**
     * 将任务实例状态设置为运行中（RUNNING）
     */
    public void running() {
        this.status = InstanceStatus.RUNNING;
    }

    /**
     * 将任务实例状态设置为执行成功（EXECUTION_SUCCEEDED），并记录结束时间
     */
    public void executeSucceeded() {
        this.status = InstanceStatus.EXECUTION_SUCCEEDED;
        this.endTime = LocalDateTime.now();
    }

    /**
     * 将任务实例状态设置为执行失败（EXECUTION_FAILED），并记录结束时间。
     * 若当前状态已经是执行失败，则不做任何操作。
     */
    public void executeFailed() {
        if (this.status == InstanceStatus.EXECUTION_FAILED) {
            return;
        }
        this.status = InstanceStatus.EXECUTION_FAILED;
        this.endTime = LocalDateTime.now();
    }

    /**
     * 将任务实例状态设置为分发失败（DISPATCH_FAILED），并记录结束时间
     */
    public void dispatchFailed() {
        this.status = InstanceStatus.DISPATCH_FAILED;
        this.endTime = LocalDateTime.now();
    }

    /**
     * 接受任务，更新版本号并记录结束时间
     *
     * @param version 任务版本号
     */
    public void acceptTask(int version) {
        this.version = version;
        this.endTime = LocalDateTime.now();
    }

    /**
     * 判断当前任务实例是否为Volume类型任务（start或end节点）
     *
     * @return 如果是Volume类型任务返回true，否则返回false
     */
    public boolean isVolume() {
        return this.defKey.equals("start") || this.defKey.equals("end");
    }

    /**
     * 判断当前任务实例是否为Volume创建任务（start节点）
     *
     * @return 如果是Volume创建任务返回true，否则返回false
     */
    public boolean isCreationVolume() {
        return this.defKey.equals("start");
    }

    /**
     * 判断当前任务实例是否为Volume删除任务（end节点）
     *
     * @return 如果是Volume删除任务返回true，否则返回false
     */
    public boolean isDeletionVolume() {
        return this.defKey.equals("end");
    }

    /**
     * 判断当前任务实例是否为缓存任务
     *
     * @return 如果是缓存任务返回true，否则返回false
     */
    public boolean isCache() {
        return this.asyncTaskRef.equals("cache");
    }

    /**
     * 设置Worker ID，标识执行该任务的Worker
     *
     * @param workerId Worker的唯一标识
     */
    public void setWorkerId(String workerId) {
        this.workerId = workerId;
    }

    /**
     * 获取任务实例ID
     *
     * @return 任务实例ID
     */
    public String getId() {
        return id;
    }

    /**
     * 获取执行顺序号
     *
     * @return 执行顺序号
     */
    public int getSerialNo() {
        return serialNo;
    }

    /**
     * 获取任务定义Key，表示任务定义类型
     *
     * @return 任务定义Key
     */
    public String getDefKey() {
        return defKey;
    }

    /**
     * 获取节点定义快照信息
     *
     * @return 节点定义快照
     */
    public NodeInfo getNodeInfo() {
        return nodeInfo;
    }

    /**
     * 获取流程定义上下文中的AsyncTask唯一标识
     *
     * @return AsyncTask唯一标识
     */
    public String getAsyncTaskRef() {
        return asyncTaskRef;
    }

    /**
     * 获取流程定义引用
     *
     * @return 流程定义引用
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 获取流程定义版本
     *
     * @return 流程定义版本
     */
    public String getWorkflowVersion() {
        return workflowVersion;
    }

    /**
     * 获取外部业务ID，必须唯一
     *
     * @return 外部业务ID
     */
    public String getBusinessId() {
        return businessId;
    }

    /**
     * 获取外部触发ID，流程实例唯一
     *
     * @return 外部触发ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取任务开始时间
     *
     * @return 任务开始时间
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * 获取任务结束时间
     *
     * @return 任务结束时间，若任务尚未结束则返回null
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * 获取任务运行状态
     *
     * @return 任务运行状态
     */
    public InstanceStatus getStatus() {
        return status;
    }

    /**
     * 获取执行该任务的Worker ID
     *
     * @return Worker ID
     */
    public String getWorkerId() {
        return workerId;
    }

    /**
     * 获取任务版本号
     *
     * @return 任务版本号
     */
    public Integer getVersion() {
        return version;
    }

    /**
     * TaskInstance 的构建器，用于创建 TaskInstance 实例。
     * <p>
     * 采用建造者模式，支持链式调用设置各属性值，最终通过 {@link #build()} 构建实例。
     * ID默认使用UUID生成（去除连字符）。
     * </p>
     */
    public static final class Builder {
        /** 任务实例ID，默认使用UUID生成（去除连字符） */
        // TODO 暂时使用UUID的值
        private String id = UUID.randomUUID().toString().replace("-", "");
        /** 执行顺序号 */
        private int serialNo;
        /** 任务定义Key */
        private String defKey;
        /** 节点定义快照 */
        private NodeInfo nodeInfo;
        /** AsyncTask唯一标识 */
        private String asyncTaskRef;
        /** 流程定义引用 */
        private String workflowRef;
        /** 流程定义版本 */
        private String workflowVersion;
        /** 外部业务ID */
        private String businessId;
        /** 外部触发ID */
        private String triggerId;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 TaskInstance 构建器实例
         *
         * @return 新的构建器实例
         */
        public static Builder anInstance() {
            return new Builder();
        }

        /**
         * 设置执行顺序号
         *
         * @param serialNo 执行顺序号
         * @return 当前构建器实例
         */
        public Builder serialNo(int serialNo) {
            this.serialNo = serialNo;
            return this;
        }

        /**
         * 设置任务定义Key
         *
         * @param defKey 任务定义Key
         * @return 当前构建器实例
         */
        public Builder defKey(String defKey) {
            this.defKey = defKey;
            return this;
        }

        /**
         * 设置节点定义快照
         *
         * @param nodeInfo 节点定义快照
         * @return 当前构建器实例
         */
        public Builder nodeInfo(NodeInfo nodeInfo) {
            this.nodeInfo = nodeInfo;
            return this;
        }

        /**
         * 设置AsyncTask唯一标识
         *
         * @param asyncTaskRef AsyncTask唯一标识
         * @return 当前构建器实例
         */
        public Builder asyncTaskRef(String asyncTaskRef) {
            this.asyncTaskRef = asyncTaskRef;
            return this;
        }

        /**
         * 设置流程定义引用
         *
         * @param workflowRef 流程定义引用
         * @return 当前构建器实例
         */
        public Builder workflowRef(String workflowRef) {
            this.workflowRef = workflowRef;
            return this;
        }

        /**
         * 设置流程定义版本
         *
         * @param workflowVersion 流程定义版本
         * @return 当前构建器实例
         */
        public Builder workflowVersion(String workflowVersion) {
            this.workflowVersion = workflowVersion;
            return this;
        }

        /**
         * 设置外部业务ID
         *
         * @param businessId 外部业务ID
         * @return 当前构建器实例
         */
        public Builder businessId(String businessId) {
            this.businessId = businessId;
            return this;
        }

        /**
         * 设置外部触发ID
         *
         * @param triggerId 外部触发ID
         * @return 当前构建器实例
         */
        public Builder triggerId(String triggerId) {
            this.triggerId = triggerId;
            return this;
        }

        /**
         * 构建 TaskInstance 实例
         *
         * @return 构建完成的 TaskInstance 实例
         */
        public TaskInstance build() {
            TaskInstance taskInstance = new TaskInstance();
            taskInstance.id = this.id;
            taskInstance.serialNo = this.serialNo;
            taskInstance.defKey = this.defKey;
            taskInstance.nodeInfo = this.nodeInfo;
            taskInstance.asyncTaskRef = this.asyncTaskRef;
            taskInstance.workflowRef = this.workflowRef;
            taskInstance.workflowVersion = this.workflowVersion;
            taskInstance.businessId = this.businessId;
            taskInstance.triggerId = this.triggerId;
            return taskInstance;
        }
    }
}
