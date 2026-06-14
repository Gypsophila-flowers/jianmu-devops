package dev.jianmu.workflow.event.definition;

/**
 * 异步任务跳过事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程中的异步任务节点被跳过时发布此事件，继承自 {@link DefinitionEvent}。
 * 通常在网关分支选择时，未选中分支的下游异步任务节点会被跳过。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class AsyncTaskSkipEvent extends DefinitionEvent {
    /**
     * AsyncTaskSkipEvent构建器，使用Builder模式创建AsyncTaskSkipEvent实例。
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

        private Builder() {
        }

        /**
         * 创建AsyncTaskSkipEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder anAsyncTaskSkipEvent() {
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
         * 构建AsyncTaskSkipEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public AsyncTaskSkipEvent build() {
            AsyncTaskSkipEvent asyncTaskSkipEvent = new AsyncTaskSkipEvent();
            asyncTaskSkipEvent.workflowRef = this.workflowRef;
            asyncTaskSkipEvent.workflowVersion = this.workflowVersion;
            asyncTaskSkipEvent.triggerId = this.triggerId;
            asyncTaskSkipEvent.nodeRef = this.nodeRef;
            asyncTaskSkipEvent.nodeType = this.nodeType;
            return asyncTaskSkipEvent;
        }
    }
}
