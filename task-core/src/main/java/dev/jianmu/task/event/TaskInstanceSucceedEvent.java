package dev.jianmu.task.event;

/**
 * 任务实例运行成功事件，属于 task-core 模块。
 * <p>
 * 当任务实例执行成功后发布此事件，携带任务实例ID、任务定义Key、
 * AsyncTask引用、触发ID和业务ID等关键信息。提供缓存任务和Volume任务
 * 的判断方法，便于事件消费者区分不同类型的成功任务。
 * </p>
 *
 * @author Ethan Liu
 */
public class TaskInstanceSucceedEvent extends BaseEvent {
    /**
     * 判断该成功事件是否来自缓存任务
     *
     * @return 如果是缓存任务返回true，否则返回false
     */
    public boolean isCache() {
        return this.asyncTaskRef.equals("cache");
    }

    /**
     * 判断该成功事件是否来自Volume类型任务（start或end节点）
     *
     * @return 如果是Volume类型任务返回true，否则返回false
     */
    public boolean isVolume() {
        return this.defKey.equals("start") || this.defKey.equals("end");
    }

    /**
     * 私有构造器，限制外部直接实例化，需通过 Builder 创建
     */
    private TaskInstanceSucceedEvent() {
    }

    /**
     * TaskInstanceSucceedEvent 的构建器，用于创建事件实例。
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
         * 创建 TaskInstanceSucceedEvent 构建器实例
         *
         * @return 新的构建器实例
         */
        public static Builder aTaskInstanceSucceedEvent() {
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
         * 构建 TaskInstanceSucceedEvent 实例
         *
         * @return 构建完成的事件实例
         */
        public TaskInstanceSucceedEvent build() {
            TaskInstanceSucceedEvent taskInstanceSucceedEvent = new TaskInstanceSucceedEvent();
            taskInstanceSucceedEvent.defKey = this.defKey;
            taskInstanceSucceedEvent.triggerId = this.triggerId;
            taskInstanceSucceedEvent.businessId = this.businessId;
            taskInstanceSucceedEvent.taskInstanceId = this.taskInstanceId;
            taskInstanceSucceedEvent.asyncTaskRef = this.asyncTaskRef;
            return taskInstanceSucceedEvent;
        }
    }
}
