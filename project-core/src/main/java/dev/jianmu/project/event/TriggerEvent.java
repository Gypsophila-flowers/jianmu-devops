package dev.jianmu.project.event;

import java.time.LocalDateTime;

/**
 * 项目触发事件
 * <p>
 * 属于 project-core 模块，当项目被触发执行时发布此领域事件。
 * 携带项目ID、触发ID、触发类型、关联流程定义引用及版本、触发时间等信息，
 * 用于通知其他模块响应项目触发操作。支持通过内部 Builder 构建实例。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-08-17 22:14
 */
public class TriggerEvent {
    /** 被触发的项目唯一标识 */
    private String projectId;
    /** 触发记录唯一标识 */
    private String triggerId;
    /** 触发类型标识 */
    private String triggerType;
    /** 关联流程定义引用标识 */
    private String workflowRef;
    /** 关联流程定义版本号 */
    private String workflowVersion;
    /** 触发发生时间 */
    private LocalDateTime occurredTime;

    /**
     * 获取项目ID
     *
     * @return 被触发的项目唯一标识
     */
    public String getProjectId() {
        return projectId;
    }

    /**
     * 获取触发ID
     *
     * @return 触发记录唯一标识
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取触发类型
     *
     * @return 触发类型标识
     */
    public String getTriggerType() {
        return triggerType;
    }

    /**
     * 获取关联流程定义引用标识
     *
     * @return 流程定义引用标识
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 获取关联流程定义版本号
     *
     * @return 流程定义版本号
     */
    public String getWorkflowVersion() {
        return workflowVersion;
    }

    /**
     * 获取触发发生时间
     *
     * @return 触发发生时间
     */
    public LocalDateTime getOccurredTime() {
        return occurredTime;
    }

    /**
     * 触发事件构建器
     * <p>
     * 采用建造者模式构建 TriggerEvent 实例。
     * </p>
     */
    public static final class Builder {
        /** 被触发的项目唯一标识 */
        private String projectId;
        /** 触发记录唯一标识 */
        private String triggerId;
        /** 触发类型标识 */
        private String triggerType;
        /** 关联流程定义引用标识 */
        private String workflowRef;
        /** 关联流程定义版本号 */
        private String workflowVersion;
        /** 触发发生时间 */
        private LocalDateTime occurredTime;

        /**
         * 私有构造函数，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建一个新的 Builder 实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aTriggerEvent() {
            return new Builder();
        }

        /**
         * 设置项目ID
         *
         * @param projectId 项目唯一标识
         * @return 当前 Builder 实例
         */
        public Builder projectId(String projectId) {
            this.projectId = projectId;
            return this;
        }

        /**
         * 设置触发ID
         *
         * @param triggerId 触发记录唯一标识
         * @return 当前 Builder 实例
         */
        public Builder triggerId(String triggerId) {
            this.triggerId = triggerId;
            return this;
        }

        /**
         * 设置触发类型
         *
         * @param triggerType 触发类型标识
         * @return 当前 Builder 实例
         */
        public Builder triggerType(String triggerType) {
            this.triggerType = triggerType;
            return this;
        }

        /**
         * 设置关联流程定义引用标识
         *
         * @param workflowRef 流程定义引用标识
         * @return 当前 Builder 实例
         */
        public Builder workflowRef(String workflowRef) {
            this.workflowRef = workflowRef;
            return this;
        }

        /**
         * 设置关联流程定义版本号
         *
         * @param workflowVersion 流程定义版本号
         * @return 当前 Builder 实例
         */
        public Builder workflowVersion(String workflowVersion) {
            this.workflowVersion = workflowVersion;
            return this;
        }

        /**
         * 设置触发发生时间
         *
         * @param occurredTime 触发发生时间
         * @return 当前 Builder 实例
         */
        public Builder occurredTime(LocalDateTime occurredTime) {
            this.occurredTime = occurredTime;
            return this;
        }

        /**
         * 构建 TriggerEvent 实例
         *
         * @return 构建完成的触发事件实例
         */
        public TriggerEvent build() {
            TriggerEvent triggerEvent = new TriggerEvent();
            triggerEvent.workflowVersion = this.workflowVersion;
            triggerEvent.workflowRef = this.workflowRef;
            triggerEvent.projectId = this.projectId;
            triggerEvent.triggerId = this.triggerId;
            triggerEvent.triggerType = this.triggerType;
            triggerEvent.occurredTime = this.occurredTime;
            return triggerEvent;
        }
    }
}
