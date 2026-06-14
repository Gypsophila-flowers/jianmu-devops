package dev.jianmu.workflow.event.process;

/**
 * 流程终止事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程实例被终止时发布此事件，继承自 {@link ProcessEvent}。
 * 表示流程实例被强制终止，不再继续执行。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-01
 */
public class ProcessTerminatedEvent extends ProcessEvent {
    /**
     * ProcessTerminatedEvent构建器，使用Builder模式创建ProcessTerminatedEvent实例。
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
         * 创建ProcessTerminatedEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aProcessTerminatedEvent() {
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
         * 构建ProcessTerminatedEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public ProcessTerminatedEvent build() {
            ProcessTerminatedEvent processTerminatedEvent = new ProcessTerminatedEvent();
            processTerminatedEvent.workflowRef = this.workflowRef;
            processTerminatedEvent.workflowVersion = this.workflowVersion;
            processTerminatedEvent.workflowInstanceId = this.workflowInstanceId;
            processTerminatedEvent.triggerId = this.triggerId;
            return processTerminatedEvent;
        }
    }
}
