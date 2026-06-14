package dev.jianmu.trigger.event;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 触发器事件
 * <p>
 * 属于 trigger-core 模块，是触发器领域的事件实体。
 * 当触发器条件满足时产生此事件，记录触发发生的完整上下文信息，
 * 包括关联的项目、触发器、Webhook 请求、触发类型、负载内容和触发参数等。
 * 该事件是触发器与流程引擎之间的核心通信载体。
 * </p>
 *
 * @author Ethan Liu
 */
public class TriggerEvent {
    /** 触发事件唯一标识 */
    private String id;
    /** 关联的项目ID */
    private String projectId;
    /** 关联的触发器ID */
    private String triggerId;
    /** 关联的 Webhook 请求ID */
    private String webRequestId;
    /** 触发类型标识（如 CRON、WEBHOOK 等） */
    private String triggerType;
    /** 触发事件的原始负载数据 */
    private String payload;
    /** 事件发生的时间 */
    private LocalDateTime occurredTime;
    /** 触发事件参数列表 */
    private List<TriggerEventParameter> parameters;

    /**
     * 设置触发事件负载内容
     *
     * @param payload 触发事件的原始负载数据
     */
    public void setPayload(String payload) {
        this.payload = payload;
    }

    /**
     * 设置触发事件参数列表
     *
     * @param parameters 触发事件的参数列表
     */
    public void setParameters(List<TriggerEventParameter> parameters) {
        this.parameters = parameters;
    }

    /**
     * 获取触发事件唯一标识
     *
     * @return 事件ID
     */
    public String getId() {
        return id;
    }

    /**
     * 获取关联的项目ID
     *
     * @return 项目ID
     */
    public String getProjectId() {
        return projectId;
    }

    /**
     * 获取关联的触发器ID
     *
     * @return 触发器ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取关联的 Webhook 请求ID
     * <p>
     * 当触发类型为 WEBHOOK 时，该值关联到对应的 WebRequest 记录
     * </p>
     *
     * @return Webhook 请求ID
     */
    public String getWebRequestId() {
        return webRequestId;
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
     * 获取触发事件负载内容
     *
     * @return 触发事件的原始负载数据
     */
    public String getPayload() {
        return payload;
    }

    /**
     * 获取触发发生时间
     *
     * @return 事件发生的时间
     */
    public LocalDateTime getOccurredTime() {
        return occurredTime;
    }

    /**
     * 获取触发事件参数列表
     * <p>
     * 如果参数列表为 null，返回空列表而非 null
     * </p>
     *
     * @return 触发事件参数列表，不会返回 null
     */
    public List<TriggerEventParameter> getParameters() {
        if (parameters == null) {
            return List.of();
        }
        return parameters;
    }

    /**
     * 触发器事件构建器
     * <p>
     * 采用建造者模式创建 TriggerEvent 实例，构建时自动生成唯一ID和当前触发时间。
     * </p>
     */
    public static final class Builder {
        /** 关联的项目ID */
        private String projectId;
        /** 关联的触发器ID */
        private String triggerId;
        /** 关联的 Webhook 请求ID */
        private String webRequestId;
        /** 触发类型标识 */
        private String triggerType;
        /** 触发事件负载内容 */
        private String payload;
        /** 触发事件参数列表 */
        private List<TriggerEventParameter> parameters;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建触发器事件构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aTriggerEvent() {
            return new Builder();
        }

        /**
         * 设置关联的项目ID
         *
         * @param projectId 项目ID
         * @return 当前构建器实例
         */
        public Builder projectId(String projectId) {
            this.projectId = projectId;
            return this;
        }

        /**
         * 设置关联的触发器ID
         *
         * @param triggerId 触发器ID
         * @return 当前构建器实例
         */
        public Builder triggerId(String triggerId) {
            this.triggerId = triggerId;
            return this;
        }

        /**
         * 设置关联的 Webhook 请求ID
         *
         * @param webRequestId Webhook 请求ID
         * @return 当前构建器实例
         */
        public Builder webRequestId(String webRequestId) {
            this.webRequestId = webRequestId;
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
         * 设置触发事件负载内容
         *
         * @param payload 触发事件的原始负载数据
         * @return 当前构建器实例
         */
        public Builder payload(String payload) {
            this.payload = payload;
            return this;
        }

        /**
         * 设置触发事件参数列表
         *
         * @param parameters 触发事件的参数列表
         * @return 当前构建器实例
         */
        public Builder parameters(List<TriggerEventParameter> parameters) {
            this.parameters = parameters;
            return this;
        }

        /**
         * 构建触发器事件实例
         * <p>
         * 自动生成基于 UUID 的唯一标识（去除连字符），并记录当前时间为触发发生时间
         * </p>
         *
         * @return 构建完成的 TriggerEvent 实例
         */
        public TriggerEvent build() {
            TriggerEvent triggerEvent = new TriggerEvent();
            triggerEvent.id = UUID.randomUUID().toString().replace("-", "");
            triggerEvent.occurredTime = LocalDateTime.now();
            triggerEvent.parameters = this.parameters;
            triggerEvent.projectId = this.projectId;
            triggerEvent.triggerId = this.triggerId;
            triggerEvent.webRequestId = this.webRequestId;
            triggerEvent.triggerType = this.triggerType;
            triggerEvent.payload = this.payload;
            return triggerEvent;
        }
    }

    /**
     * 返回触发器事件的字符串表示
     *
     * @return 包含事件ID、项目ID、触发器ID、Webhook请求ID、触发类型、负载和发生时间的字符串表示
     */
    @Override
    public String toString() {
        return "TriggerEvent{" +
                "id='" + id + '\'' +
                ", projectId='" + projectId + '\'' +
                ", triggerId='" + triggerId + '\'' +
                ", webRequestId='" + webRequestId + '\'' +
                ", triggerType='" + triggerType + '\'' +
                ", payload='" + payload + '\'' +
                ", occurredTime=" + occurredTime +
                '}';
    }
}
