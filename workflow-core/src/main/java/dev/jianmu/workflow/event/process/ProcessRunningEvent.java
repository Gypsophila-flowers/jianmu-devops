package dev.jianmu.workflow.event.process;

/**
 * 流程运行中事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程实例恢复运行时发布此事件，继承自 {@link ProcessEvent}。
 * 表示流程实例从挂起状态恢复为运行状态。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-01
 */
public class ProcessRunningEvent extends ProcessEvent {
    /**
     * ProcessRunningEvent构建器，使用Builder模式创建ProcessRunningEvent实例。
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
        /** 节点唯一引用名称 */
        private String nodeRef;
        /** 节点类型 */
        private String nodeType;

        private Builder() {
        }

        /**
         * 创建ProcessRunningEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aProcessRunningEvent() {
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

        public Builder nodeRef(String nodeRef) {
            this.nodeRef = nodeRef;
            return this;
        }

        public Builder nodeType(String nodeType) {
            this.nodeType = nodeType;
            return this;
        }

        /**
         * 构建ProcessRunningEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public ProcessRunningEvent build() {
            ProcessRunningEvent processRunningEvent = new ProcessRunningEvent();
            processRunningEvent.workflowVersion = this.workflowVersion;
            processRunningEvent.workflowInstanceId = this.workflowInstanceId;
            processRunningEvent.nodeType = this.nodeType;
            processRunningEvent.workflowRef = this.workflowRef;
            processRunningEvent.triggerId = this.triggerId;
            processRunningEvent.nodeRef = this.nodeRef;
            return processRunningEvent;
        }
    }
}
