package dev.jianmu.trigger.aggregate;

import java.util.UUID;

/**
 * 触发器聚合根
 * <p>
 * 属于 trigger-core 模块，是触发器领域的核心聚合根实体。
 * 表示一个项目关联的触发器配置，支持三种触发类型：定时调度（CRON）、Webhook 回调和手动触发（MANUAL）。
 * 触发器通过调度表达式或 Webhook 配置来定义触发条件，当条件满足时触发项目流程执行。
 * </p>
 *
 * @author Ethan Liu
 */
public class Trigger {
    /**
     * 触发器类型枚举
     * <p>
     * 定义触发器的触发方式：
     * <ul>
     *   <li>CRON - 定时调度触发，基于 cron 表达式</li>
     *   <li>WEBHOOK - Webhook 回调触发，基于外部 HTTP 请求</li>
     *   <li>MANUAL - 手动触发</li>
     * </ul>
     * </p>
     */
    public enum Type {
        CRON,
        WEBHOOK,
        MANUAL
    }

    /** 触发器唯一标识 */
    private String id;
    /** 关联的项目ID */
    private String projectId;
    /** 触发器类型 */
    private Type type;
    /** 调度表达式，当类型为 CRON 时为 cron 表达式 */
    private String schedule;
    /** Webhook 配置，当类型为 WEBHOOK 时包含详细配置信息 */
    private Webhook webhook;

    /**
     * 获取触发器唯一标识
     *
     * @return 触发器ID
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
     * 获取触发器类型
     *
     * @return 触发器类型枚举值
     */
    public Type getType() {
        return type;
    }

    /**
     * 获取调度表达式
     * <p>
     * 当触发器类型为 CRON 时，该值为 cron 调度表达式
     * </p>
     *
     * @return 调度表达式
     */
    public String getSchedule() {
        return schedule;
    }

    /**
     * 获取 Webhook 配置
     * <p>
     * 当触发器类型为 WEBHOOK 时，该值包含 Webhook 的详细配置信息
     * </p>
     *
     * @return Webhook 配置对象，非 Webhook 类型时可能为 null
     */
    public Webhook getWebhook() {
        return webhook;
    }

    /**
     * 设置触发器类型
     *
     * @param type 触发器类型枚举值
     */
    public void setType(Type type) {
        this.type = type;
    }

    /**
     * 设置调度表达式
     *
     * @param schedule cron 调度表达式
     */
    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    /**
     * 设置 Webhook 配置
     *
     * @param webhook Webhook 配置对象
     */
    public void setWebhook(Webhook webhook) {
        this.webhook = webhook;
    }

    /**
     * 触发器构建器
     * <p>
     * 采用建造者模式创建 Trigger 实例，构建时自动生成唯一ID。
     * </p>
     */
    public static final class Builder {
        /** 关联的项目ID */
        private String projectId;
        /** 触发器类型 */
        private Type type;
        /** 调度表达式 */
        private String schedule;
        /** Webhook 配置 */
        private Webhook webhook;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建触发器构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aTrigger() {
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
         * 设置触发器类型
         *
         * @param type 触发器类型枚举值
         * @return 当前构建器实例
         */
        public Builder type(Type type) {
            this.type = type;
            return this;
        }

        /**
         * 设置调度表达式
         *
         * @param schedule cron 调度表达式
         * @return 当前构建器实例
         */
        public Builder schedule(String schedule) {
            this.schedule = schedule;
            return this;
        }

        /**
         * 设置 Webhook 配置
         *
         * @param webhook Webhook 配置对象
         * @return 当前构建器实例
         */
        public Builder webhook(Webhook webhook) {
            this.webhook = webhook;
            return this;
        }

        /**
         * 构建触发器实例
         * <p>
         * 自动生成基于 UUID 的唯一标识（去除连字符）
         * </p>
         *
         * @return 构建完成的 Trigger 实例
         */
        public Trigger build() {
            Trigger trigger = new Trigger();
            trigger.id = UUID.randomUUID().toString().replace("-", "");
            trigger.schedule = this.schedule;
            trigger.webhook = this.webhook;
            trigger.projectId = this.projectId;
            trigger.type = this.type;
            return trigger;
        }
    }
}
