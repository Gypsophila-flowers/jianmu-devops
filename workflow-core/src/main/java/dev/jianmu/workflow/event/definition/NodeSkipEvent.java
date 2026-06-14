package dev.jianmu.workflow.event.definition;

/**
 * 节点跳过事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程中的某个节点被跳过时发布此事件，继承自 {@link DefinitionEvent}。
 * 通常在网关分支选择时，未选中分支的下游节点会被跳过。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class NodeSkipEvent extends DefinitionEvent {
    /**
     * NodeSkipEvent构建器，使用Builder模式创建NodeSkipEvent实例。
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
        /** 节点类型 */
        private String nodeType;
        /** 事件发送者 */
        private String sender;

        private Builder() {
        }

        /**
         * 创建NodeSkipEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aNodeSkipEvent() {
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

        /**
         * 设置事件发送者。
         *
         * @param sender 事件发送者节点引用名称
         * @return 构建器实例
         */
        public Builder sender(String sender) {
            this.sender = sender;
            return this;
        }

        /**
         * 构建NodeSkipEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public NodeSkipEvent build() {
            NodeSkipEvent nodeSkipEvent = new NodeSkipEvent();
            nodeSkipEvent.triggerId = this.triggerId;
            nodeSkipEvent.nodeType = this.nodeType;
            nodeSkipEvent.workflowVersion = this.workflowVersion;
            nodeSkipEvent.nodeRef = this.nodeRef;
            nodeSkipEvent.workflowRef = this.workflowRef;
            nodeSkipEvent.sender = this.sender;
            return nodeSkipEvent;
        }
    }
}
