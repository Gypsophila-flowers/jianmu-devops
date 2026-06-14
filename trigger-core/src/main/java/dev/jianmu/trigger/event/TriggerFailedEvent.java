package dev.jianmu.trigger.event;

/**
 * 触发失败事件
 * <p>
 * 属于 trigger-core 模块，是触发器领域的事件实体。
 * 当触发器触发流程执行失败时产生此事件，记录失败的触发器ID和触发类型，
 * 用于触发失败的后续处理和通知。
 * </p>
 *
 * @author Daihw
 */
public class TriggerFailedEvent {
    /** 触发失败的触发器ID */
    private String triggerId;
    /** 触发类型标识（如 CRON、WEBHOOK 等） */
    private String triggerType;

    /**
     * 获取触发器ID
     *
     * @return 触发失败的触发器ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取触发类型
     *
     * @return 触发类型标识（如 CRON、WEBHOOK 等）
     */
    public String getTriggerType() {
        return triggerType;
    }

    /**
     * 触发失败事件构建器
     * <p>
     * 采用建造者模式创建 TriggerFailedEvent 实例
     * </p>
     */
    public static final class Builder {
        /** 触发失败的触发器ID */
        private String triggerId;
        /** 触发类型标识 */
        private String triggerType;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建触发失败事件构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aTriggerFailedEvent() {
            return new Builder();
        }

        /**
         * 设置触发器ID
         *
         * @param triggerId 触发失败的触发器ID
         * @return 当前构建器实例
         */
        public Builder triggerId(String triggerId) {
            this.triggerId = triggerId;
            return this;
        }

        /**
         * 设置触发类型
         *
         * @param triggerType 触发类型标识
         * @return 当前构建器实例
         */
        public Builder triggerType(String triggerType) {
            this.triggerType = triggerType;
            return this;
        }

        /**
         * 构建触发失败事件实例
         *
         * @return 构建完成的 TriggerFailedEvent 实例
         */
        public TriggerFailedEvent build() {
            TriggerFailedEvent triggerFailedEvent = new TriggerFailedEvent();
            triggerFailedEvent.triggerId = this.triggerId;
            triggerFailedEvent.triggerType = this.triggerType;
            return triggerFailedEvent;
        }
    }
}
