package dev.jianmu.workflow.event.process;

/**
 * 流程未运行事件，属于 workflow-core 模块事件层。
 * <p>
 * 当对不在运行状态的流程实例执行操作时发布此事件，继承自 {@link ProcessEvent}。
 * 表示流程实例当前未处于运行状态，无法执行请求的操作。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-01
 */
public class ProcessNotRunningEvent extends ProcessEvent {
    /**
     * ProcessNotRunningEvent构建器，使用Builder模式创建ProcessNotRunningEvent实例。
     */
    public static final class Builder {
        /** 流程定义唯一引用名称 */
        private String workflowRef;
        /** 流程定义版本 */
        private String workflowVersion;
        // 流程实例ID
        protected String workflowInstanceId;
        /** 触发器ID */
        private String triggerId;
        // 节点唯一引用名称
        protected String nodeRef;
        // 节点类型
        protected String nodeType;

        private Builder() {
        }

        /**
         * 创建ProcessNotRunningEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aProcessNotRunningEvent() {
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
         * 构建ProcessNotRunningEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public ProcessNotRunningEvent build() {
            ProcessNotRunningEvent processNotRunningEvent = new ProcessNotRunningEvent();
            processNotRunningEvent.workflowRef = this.workflowRef;
            processNotRunningEvent.workflowVersion = this.workflowVersion;
            processNotRunningEvent.workflowInstanceId = this.workflowInstanceId;
            processNotRunningEvent.nodeType = this.nodeType;
            processNotRunningEvent.triggerId = this.triggerId;
            processNotRunningEvent.nodeRef = this.nodeRef;
            return processNotRunningEvent;
        }
    }
}
