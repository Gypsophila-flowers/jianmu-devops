package dev.jianmu.task.event;

import dev.jianmu.task.aggregate.Volume;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 存储卷创建事件，属于 task-core 模块。
 * <p>
 * 当新的存储卷被创建时发布此事件，携带存储卷名称、作用域和关联的流程定义引用。
 * 直接实现 {@link DomainEvent} 接口，不继承 {@link BaseEvent}，
 * 因为存储卷事件与任务实例事件的属性结构不同。
 * </p>
 *
 * @author Daihw
 */
public class VolumeCreatedEvent implements DomainEvent {
    /** 事件触发时间 */
    private final LocalDateTime occurredTime = LocalDateTime.now();
    /** 事件唯一标识 */
    private final String identify = UUID.randomUUID().toString().replace("-", "");

    /** 存储卷名称 */
    private String name;
    /** 存储卷作用域 */
    private Volume.Scope scope;
    /** 关联的流程定义引用 */
    private String workflowRef;

    /**
     * 获取事件触发时间
     *
     * @return 事件触发时间
     */
    @Override
    public LocalDateTime getOccurredTime() {
        return this.occurredTime;
    }

    /**
     * 获取事件唯一标识
     *
     * @return 事件唯一标识
     */
    @Override
    public String getIdentify() {
        return this.identify;
    }

    /**
     * 获取存储卷名称
     *
     * @return 存储卷名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取存储卷作用域
     *
     * @return 存储卷作用域
     */
    public Volume.Scope getScope() {
        return scope;
    }

    /**
     * 获取关联的流程定义引用
     *
     * @return 流程定义引用
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 创建 VolumeCreatedEvent 构建器实例
     *
     * @return 新的构建器实例
     */
    public static Builder aVolumeCreatedEvent() {
        return new Builder();
    }

    /**
     * VolumeCreatedEvent 的构建器，用于创建事件实例。
     * <p>
     * 采用建造者模式，支持链式调用设置事件属性，最终通过 {@link #build()} 构建事件实例。
     * </p>
     */
    public static class Builder{
        /** 存储卷名称 */
        private String name;
        /** 存储卷作用域 */
        private Volume.Scope scope;
        /** 关联的流程定义引用 */
        private String workflowRef;

        /**
         * 设置存储卷名称
         *
         * @param name 存储卷名称
         * @return 当前构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置存储卷作用域
         *
         * @param scope 存储卷作用域
         * @return 当前构建器实例
         */
        public Builder scope(Volume.Scope scope) {
            this.scope = scope;
            return this;
        }

        /**
         * 设置关联的流程定义引用
         *
         * @param workflowRef 流程定义引用
         * @return 当前构建器实例
         */
        public Builder workflowRef(String workflowRef) {
            this.workflowRef = workflowRef;
            return this;
        }

        /**
         * 构建 VolumeCreatedEvent 实例
         *
         * @return 构建完成的事件实例
         */
        public VolumeCreatedEvent build() {
            var event = new VolumeCreatedEvent();
            event.name = this.name;
            event.scope = this.scope;
            event.workflowRef = this.workflowRef;
            return event;
        }
    }
}
