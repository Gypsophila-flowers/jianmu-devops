package dev.jianmu.workflow.event.definition;

/**
 * 异步任务激活事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程中的异步任务节点被激活时发布此事件，继承自 {@link DefinitionEvent}。
 * 包含激活的异步任务节点引用名称、类型和乐观锁版本号信息。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class AsyncTaskActivatingEvent extends DefinitionEvent {
    /** 乐观锁版本号 */
    private int version;

    /**
     * 获取乐观锁版本号。
     *
     * @return 版本号
     */
    public int getVersion() {
        return version;
    }

    private AsyncTaskActivatingEvent() {
    }

    /**
     * AsyncTaskActivatingEvent构建器，使用Builder模式创建AsyncTaskActivatingEvent实例。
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
        /** 乐观锁版本号 */
        private int version;

        private Builder() {
        }

        /**
         * 创建AsyncTaskActivatingEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder anAsyncTaskActivatingEvent() {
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
         * 构建AsyncTaskActivatingEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public AsyncTaskActivatingEvent build() {
            AsyncTaskActivatingEvent asyncTaskActivatingEvent = new AsyncTaskActivatingEvent();
            asyncTaskActivatingEvent.workflowVersion = this.workflowVersion;
            asyncTaskActivatingEvent.nodeType = this.nodeType;
            asyncTaskActivatingEvent.workflowRef = this.workflowRef;
            asyncTaskActivatingEvent.triggerId = this.triggerId;
            asyncTaskActivatingEvent.nodeRef = this.nodeRef;
            asyncTaskActivatingEvent.version = this.version;
            return asyncTaskActivatingEvent;
        }
    }
}
