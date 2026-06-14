package dev.jianmu.task.event;

/**
 * 任务实例创建事件，属于 task-core 模块。
 * <p>
 * 当新的任务实例被创建时发布此事件，携带任务实例ID、任务定义Key、
 * AsyncTask引用、触发ID和业务ID等关键信息，用于通知其他领域对象
 * 任务实例的创建。
 * </p>
 *
 * @author Ethan Liu
 */
public class TaskInstanceCreatedEvent extends BaseEvent {
    /**
     * 私有构造器，限制外部直接实例化，需通过 Builder 创建
     */
    private TaskInstanceCreatedEvent() {
    }

    /**
     * TaskInstanceCreatedEvent 的构建器，用于创建事件实例。
     * <p>
     * 采用建造者模式，支持链式调用设置事件属性，最终通过 {@link #build()} 构建事件实例。
     * </p>
     */
    public static final class Builder {
        /** 任务实例ID */
        protected String taskInstanceId;
        /** 任务定义Key */
        protected String defKey;
        /** AsyncTask唯一标识 */
        protected String asyncTaskRef;
        /** 外部触发ID */
        protected String triggerId;
        /** 外部业务ID */
        protected String businessId;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 TaskInstanceCreatedEvent 构建器实例
         *
         * @return 新的构建器实例
         */
        public static Builder aTaskInstanceCreatedEvent() {
            return new Builder();
        }

        /**
         * 设置任务实例ID
         *
         * @param taskInstanceId 任务实例ID
         * @return 当前构建器实例
         */
        public Builder taskInstanceId(String taskInstanceId) {
            this.taskInstanceId = taskInstanceId;
            return this;
        }

        /**
         * 设置任务定义Key
         *
         * @param defKey 任务定义Key
         * @return 当前构建器实例
         */
        public Builder defKey(String defKey) {
            this.defKey = defKey;
            return this;
        }

        /**
         * 设置AsyncTask唯一标识
         *
         * @param asyncTaskRef AsyncTask唯一标识
         * @return 当前构建器实例
         */
        public Builder asyncTaskRef(String asyncTaskRef) {
            this.asyncTaskRef = asyncTaskRef;
            return this;
        }

        /**
         * 设置外部触发ID
         *
         * @param triggerId 外部触发ID
         * @return 当前构建器实例
         */
        public Builder triggerId(String triggerId) {
            this.triggerId = triggerId;
            return this;
        }

        /**
         * 设置外部业务ID
         *
         * @param businessId 外部业务ID
         * @return 当前构建器实例
         */
        public Builder businessId(String businessId) {
            this.businessId = businessId;
            return this;
        }

        /**
         * 构建 TaskInstanceCreatedEvent 实例
         *
         * @return 构建完成的事件实例
         */
        public TaskInstanceCreatedEvent build() {
            TaskInstanceCreatedEvent taskInstanceCreatedEvent = new TaskInstanceCreatedEvent();
            taskInstanceCreatedEvent.defKey = this.defKey;
            taskInstanceCreatedEvent.triggerId = this.triggerId;
            taskInstanceCreatedEvent.businessId = this.businessId;
            taskInstanceCreatedEvent.taskInstanceId = this.taskInstanceId;
            taskInstanceCreatedEvent.asyncTaskRef = this.asyncTaskRef;
            return taskInstanceCreatedEvent;
        }
    }
}
