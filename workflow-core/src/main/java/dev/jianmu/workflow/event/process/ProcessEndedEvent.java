package dev.jianmu.workflow.event.process;

/**
 * 流程结束事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程实例正常执行完成时发布此事件，继承自 {@link ProcessEvent}。
 * 表示流程实例的所有节点均已执行完毕。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-01
 */
public class ProcessEndedEvent extends ProcessEvent {
    /**
     * ProcessEndedEvent构建器，使用Builder模式创建ProcessEndedEvent实例。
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
         * 创建ProcessEndedEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aProcessEndedEvent() {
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
         * 构建ProcessEndedEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public ProcessEndedEvent build() {
            ProcessEndedEvent processEndedEvent = new ProcessEndedEvent();
            processEndedEvent.workflowRef = this.workflowRef;
            processEndedEvent.workflowVersion = this.workflowVersion;
            processEndedEvent.workflowInstanceId = this.workflowInstanceId;
            processEndedEvent.triggerId = this.triggerId;
            return processEndedEvent;
        }
    }
}
