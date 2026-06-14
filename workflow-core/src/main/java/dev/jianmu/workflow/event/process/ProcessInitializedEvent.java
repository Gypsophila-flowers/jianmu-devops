package dev.jianmu.workflow.event.process;

/**
 * 流程初始化事件，属于 workflow-core 模块事件层。
 * <p>
 * 当流程实例被初始化时发布此事件，继承自 {@link ProcessEvent}。
 * 表示流程实例已完成初始化，准备开始执行。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-01
 */
public class ProcessInitializedEvent extends ProcessEvent {
    /**
     * ProcessInitializedEvent构建器，使用Builder模式创建ProcessInitializedEvent实例。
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

        private Builder() {
        }

        /**
         * 创建ProcessInitializedEvent构建器实例。
         *
         * @return 构建器实例
         */
        public static Builder aProcessInitializedEvent() {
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
         * 构建ProcessInitializedEvent实例。
         *
         * @return 构建完成的事件实例
         */
        public ProcessInitializedEvent build() {
            ProcessInitializedEvent processInitializedEvent = new ProcessInitializedEvent();
            processInitializedEvent.workflowRef = this.workflowRef;
            processInitializedEvent.workflowVersion = this.workflowVersion;
            processInitializedEvent.workflowInstanceId = this.workflowInstanceId;
            processInitializedEvent.triggerId = this.triggerId;
            return processInitializedEvent;
        }
    }
}
