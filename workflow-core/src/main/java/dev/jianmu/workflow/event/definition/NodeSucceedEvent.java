package dev.jianmu.workflow.event.definition;

/**
 * 节点执行成功事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程中的某个节点执行成功时发布此事件，继承自 {@link DefinitionEvent}。
 * 包含下一个目标节点引用和乐观锁版本号信息。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class NodeSucceedEvent extends DefinitionEvent {
    /** 下一个目标节点引用 */
    private String nextTarget;
    /** 乐观锁版本号 */
    private int version;

    /**
     * 获取下一个目标节点引用。
     *
     * @return 下一个目标节点引用名称
     */
    public String getNextTarget() {
        return nextTarget;
    }

    /**
     * 获取乐观锁版本号。
     *
     * @return 版本号
     */
    public int getVersion() {
        return version;
    }

    private NodeSucceedEvent() {
    }

    /**
     * NodeSucceedEvent构建器，使用Builder模式创建NodeSucceedEvent实例。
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
        /** 下一个目标节点引用 */
        private String nextTarget;
        /** 乐观锁版本号 */
        private int version;

        private Builder() {
        }

        /**
         * 创建NodeSucceedEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aNodeSucceedEvent() {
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
         * 设置下一个目标节点引用。
         *
         * @param nextTarget 下一个目标节点引用名称
         * @return 构建器实例
         */
        public Builder nextTarget(String nextTarget) {
            this.nextTarget = nextTarget;
            return this;
        }

        /**
         * 设置乐观锁版本号。
         *
         * @param version 版本号
         * @return 构建器实例
         */
        public Builder version(int version) {
            this.version = version;
            return this;
        }

        /**
         * 构建NodeSucceedEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public NodeSucceedEvent build() {
            NodeSucceedEvent nodeSucceedEvent = new NodeSucceedEvent();
            nodeSucceedEvent.workflowRef = this.workflowRef;
            nodeSucceedEvent.workflowVersion = this.workflowVersion;
            nodeSucceedEvent.nodeType = this.nodeType;
            nodeSucceedEvent.nodeRef = this.nodeRef;
            nodeSucceedEvent.nextTarget = this.nextTarget;
            nodeSucceedEvent.triggerId = this.triggerId;
            nodeSucceedEvent.version = this.version;
            return nodeSucceedEvent;
        }
    }
}
