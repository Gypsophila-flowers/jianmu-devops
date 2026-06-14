package dev.jianmu.workflow.event.definition;

/**
 * 节点激活事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程中的某个节点被激活时发布此事件，继承自 {@link DefinitionEvent}。
 * 包含激活节点的引用名称、类型和事件发送者信息。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class NodeActivatingEvent extends DefinitionEvent {
    /**
     * NodeActivatingEvent构建器，使用Builder模式创建NodeActivatingEvent实例。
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
         * 创建NodeActivatingEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aNodeActivatingEvent() {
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
         * 设置节点类型。
         *
         * @param nodeType 节点类型
         * @return 构建器实例
         */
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
         * 构建NodeActivatingEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public NodeActivatingEvent build() {
            NodeActivatingEvent nodeActivatingEvent = new NodeActivatingEvent();
            nodeActivatingEvent.workflowRef = this.workflowRef;
            nodeActivatingEvent.workflowVersion = this.workflowVersion;
            nodeActivatingEvent.triggerId = this.triggerId;
            nodeActivatingEvent.nodeRef = this.nodeRef;
            nodeActivatingEvent.nodeType = this.nodeType;
            nodeActivatingEvent.sender = this.sender;
            return nodeActivatingEvent;
        }
    }
}
