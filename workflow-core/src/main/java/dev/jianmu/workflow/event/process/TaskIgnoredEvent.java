package dev.jianmu.workflow.event.process;

/**
 * 任务忽略事件，属于 workflow-core 模块事件层。
 * <p>
 * 当异步任务实例被忽略时发布此事件，继承自 {@link AsyncTaskInstanceEvent}。
 * 表示任务实例的错误被忽略处理，流程将继续执行。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-02
 */
public class TaskIgnoredEvent extends AsyncTaskInstanceEvent {
    private TaskIgnoredEvent() {
    }

    /**
     * TaskIgnoredEvent构建器，使用Builder模式创建TaskIgnoredEvent实例。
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
        /** 异步任务实例ID */
        private String asyncTaskInstanceId;
        /** 节点唯一引用名称 */
        private String nodeRef;
        /** 节点类型 */
        private String nodeType;

        private Builder() {
        }

        /**
         * 创建TaskIgnoredEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aTaskIgnoredEvent() {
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
         * 设置异步任务实例ID。
         *
         * @param asyncTaskInstanceId 异步任务实例ID
         * @return 构建器实例
         */
        public Builder asyncTaskInstanceId(String asyncTaskInstanceId) {
            this.asyncTaskInstanceId = asyncTaskInstanceId;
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
         * 构建TaskIgnoredEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public TaskIgnoredEvent build() {
            TaskIgnoredEvent taskIgnoredEvent = new TaskIgnoredEvent();
            taskIgnoredEvent.workflowRef = this.workflowRef;
            taskIgnoredEvent.workflowVersion = this.workflowVersion;
            taskIgnoredEvent.workflowInstanceId = this.workflowInstanceId;
            taskIgnoredEvent.triggerId = this.triggerId;
            taskIgnoredEvent.asyncTaskInstanceId = this.asyncTaskInstanceId;
            taskIgnoredEvent.nodeRef = this.nodeRef;
            taskIgnoredEvent.nodeType = this.nodeType;
            return taskIgnoredEvent;
        }
    }
}
