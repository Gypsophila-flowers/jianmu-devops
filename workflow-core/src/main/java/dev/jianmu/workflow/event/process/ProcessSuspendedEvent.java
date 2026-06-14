package dev.jianmu.workflow.event.process;

/**
 * 流程挂起事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程实例被挂起时发布此事件，继承自 {@link ProcessEvent}。
 * 表示流程实例因任务失败等原因暂停执行，等待处理。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-01
 */
public class ProcessSuspendedEvent extends ProcessEvent {
    /**
     * ProcessSuspendedEvent构建器，使用Builder模式创建ProcessSuspendedEvent实例。
     */
    public static final class Builder {
        /** 流程定义唯一引用名称 */
        private String workflowRef;
        /** 流程定义版本 */
        private String workflowVersion;
        /** 流程实例ID */
        private String workflowInstanceId;
        /** 触发器ID */
        private String triggerId;

        private Builder() {
        }

        /**
         * 创建ProcessSuspendedEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aProcessSuspendedEvent() {
            return new Builder();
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
         * 构建ProcessSuspendedEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public ProcessSuspendedEvent build() {
            ProcessSuspendedEvent processSuspendedEvent = new ProcessSuspendedEvent();
            processSuspendedEvent.workflowRef = this.workflowRef;
            processSuspendedEvent.workflowVersion = this.workflowVersion;
            processSuspendedEvent.workflowInstanceId = this.workflowInstanceId;
            processSuspendedEvent.triggerId = this.triggerId;
            return processSuspendedEvent;
        }
    }
}
