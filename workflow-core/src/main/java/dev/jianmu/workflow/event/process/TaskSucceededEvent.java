package dev.jianmu.workflow.event.process;

/**
 * 任务成功事件，属于 workflow-core 模块事件层。
 * <p>
 * 当异步任务实例执行成功时发布此事件，继承自 {@link AsyncTaskInstanceEvent}。
 * 表示任务实例已成功完成执行。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-02
 */
public class TaskSucceededEvent extends AsyncTaskInstanceEvent {
    /**
     * TaskSucceededEvent构建器，使用Builder模式创建TaskSucceededEvent实例。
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
         * 创建TaskSucceededEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aTaskSucceededEvent() {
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
         * 构建TaskSucceededEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public TaskSucceededEvent build() {
            TaskSucceededEvent taskSucceededEvent = new TaskSucceededEvent();
            taskSucceededEvent.workflowRef = this.workflowRef;
            taskSucceededEvent.workflowVersion = this.workflowVersion;
            taskSucceededEvent.workflowInstanceId = this.workflowInstanceId;
            taskSucceededEvent.triggerId = this.triggerId;
            taskSucceededEvent.asyncTaskInstanceId = this.asyncTaskInstanceId;
            taskSucceededEvent.nodeRef = this.nodeRef;
            taskSucceededEvent.nodeType = this.nodeType;
            return taskSucceededEvent;
        }
    }
}
