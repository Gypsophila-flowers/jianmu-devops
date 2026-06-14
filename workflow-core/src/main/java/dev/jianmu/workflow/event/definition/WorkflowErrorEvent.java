package dev.jianmu.workflow.event.definition;

/**
 * 流程错误事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程执行过程中发生错误时发布此事件，继承自 {@link DefinitionEvent}。
 * 包含错误发生的节点引用和错误信息。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class WorkflowErrorEvent extends DefinitionEvent {
    private WorkflowErrorEvent() {
    }

    /**
     * WorkflowErrorEvent构建器，使用Builder模式创建WorkflowErrorEvent实例。
     */
    public static final class Builder {
        /** 流程定义唯一引用名称 */
        protected String workflowRef;
        /** 流程定义版本 */
        protected String workflowVersion;
        /** 触发器ID */
        protected String triggerId;
        /** 节点唯一引用名称 */
        protected String nodeRef;
        /** 节点类型 **/
        protected String nodeType;
        /** 事件发送者 **/
        protected String sender;

        private Builder() {
        }

        /**
         * 创建WorkflowErrorEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aWorkflowErrorEvent() {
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

        public Builder nodeType(String nodeType) {
            this.nodeType = nodeType;
            return this;
        }

        public Builder sender(String sender) {
            this.sender = sender;
            return this;
        }

        /**
         * 构建WorkflowErrorEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public WorkflowErrorEvent build() {
            WorkflowErrorEvent workflowErrorEvent = new WorkflowErrorEvent();
            workflowErrorEvent.triggerId = this.triggerId;
            workflowErrorEvent.nodeRef = this.nodeRef;
            workflowErrorEvent.nodeType = this.nodeType;
            workflowErrorEvent.sender = this.sender;
            workflowErrorEvent.workflowRef = this.workflowRef;
            workflowErrorEvent.workflowVersion = this.workflowVersion;
            return workflowErrorEvent;
        }
    }
}
