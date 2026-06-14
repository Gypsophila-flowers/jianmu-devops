package dev.jianmu.task.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 存储卷删除事件，属于 task-core 模块。
 * <p>
 * 当存储卷被删除时发布此事件，携带存储卷ID、名称、关联的流程定义引用和删除类型。
 * 直接实现 {@link DomainEvent} 接口，不继承 {@link BaseEvent}，
 * 因为存储卷事件与任务实例事件的属性结构不同。支持按ID、名称或引用
 * 三种删除类型。
 * </p>
 *
 * @author Daihw
 */
public class VolumeDeletedEvent implements DomainEvent {
    /** 事件触发时间 */
    private final LocalDateTime occurredTime = LocalDateTime.now();
    /** 事件唯一标识 */
    private final String identify = UUID.randomUUID().toString().replace("-", "");

    /** 存储卷ID */
    private String id;
    /** 存储卷名称 */
    private String name;
    /** 关联的流程定义引用 */
    private String workflowRef;
    /** 删除类型 */
    public VolumeDeletedType deletedType;

    /**
     * 创建 VolumeDeletedEvent 构建器实例
     *
     * @return 新的构建器实例
     */
    public static Builder aVolumeDeletedEvent() {
        return new Builder();
    }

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
     * 获取存储卷ID
     *
     * @return 存储卷ID
     */
    public String getId() {
        return id;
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
     * 获取关联的流程定义引用
     *
     * @return 流程定义引用
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 存储卷删除类型枚举，标识按何种维度进行删除
     */
    public enum VolumeDeletedType {
        /** 按存储卷ID删除 */
        ID,
        /** 按存储卷名称删除 */
        NAME,
        /** 按流程定义引用删除 */
        REF
    }

    /**
     * VolumeDeletedEvent 的构建器，用于创建事件实例。
     * <p>
     * 采用建造者模式，支持链式调用设置事件属性，最终通过 {@link #build()} 构建事件实例。
     * </p>
     */
    public static class Builder {
        /** 存储卷ID */
        private String id;
        /** 存储卷名称 */
        private String name;
        /** 关联的流程定义引用 */
        private String workflowRef;
        /** 删除类型 */
        public VolumeDeletedType deletedType;

        /**
         * 设置存储卷ID
         *
         * @param id 存储卷ID
         * @return 当前构建器实例
         */
        public Builder id(String id) {
            this.id = id;
            return this;
        }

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
         * 设置删除类型
         *
         * @param deletedType 删除类型
         * @return 当前构建器实例
         */
        public Builder deletedType(VolumeDeletedType deletedType) {
            this.deletedType = deletedType;
            return this;
        }

        /**
         * 构建 VolumeDeletedEvent 实例
         *
         * @return 构建完成的事件实例
         */
        public VolumeDeletedEvent build() {
            var event = new VolumeDeletedEvent();
            event.id = this.id;
            event.name = this.name;
            event.workflowRef = this.workflowRef;
            event.deletedType = this.deletedType;
            return event;
        }
    }
}
