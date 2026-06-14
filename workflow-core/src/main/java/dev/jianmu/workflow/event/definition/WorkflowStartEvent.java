package dev.jianmu.workflow.event.definition;

/**
 * 流程启动事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程开始执行时发布此事件，继承自 {@link DefinitionEvent}。
 * 表示流程的启动信号。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class WorkflowStartEvent extends DefinitionEvent {
    /**
     * WorkflowStartEvent构建器，使用Builder模式创建WorkflowStartEvent实例。
     */
    public static final class Builder {
        /** 流程定义唯一引用名称 */
        private String workflowRef;
        /** 流程定义版本 */
        private String workflowVersion;
        /** 触发器ID */
        private String triggerId;
        /** 节点唯一引用名称 */
        private String nodeRef;

        private Builder() {
        }

        /**
         * 创建WorkflowStartEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aWorkflowStartEvent() {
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
         * 设置节点唯一引用名称。
         *
         * @param nodeRef 节点引用名称
         * @return 构建器实例
         */
        public Builder nodeRef(String nodeRef) {
            this.nodeRef = nodeRef;
            return this;
        }

        /**
         * 构建WorkflowStartEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public WorkflowStartEvent build() {
            WorkflowStartEvent workflowStartEvent = new WorkflowStartEvent();
            workflowStartEvent.workflowRef = this.workflowRef;
            workflowStartEvent.workflowVersion = this.workflowVersion;
            workflowStartEvent.triggerId = this.triggerId;
            workflowStartEvent.nodeRef = this.nodeRef;
            return workflowStartEvent;
        }
    }
}
