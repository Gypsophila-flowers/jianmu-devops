package dev.jianmu.task.aggregate;

import dev.jianmu.task.event.DomainEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 聚合根基类，属于 task-core 模块。
 * <p>
 * 提供领域事件的收集与管理能力，所有聚合根均应继承此类。
 * 子类通过 {@link #raiseEvent(DomainEvent)} 发布领域事件，
 * 通过 {@link #getUncommittedDomainEvents()} 获取尚未提交的事件列表。
 * </p>
 *
 * @author Ethan Liu
 */
public class AggregateRoot {
    /** 未提交的领域事件列表 */
    private final List<DomainEvent> events = new ArrayList<>();

    /**
     * 发布领域事件，将事件添加到未提交事件列表中。
     *
     * @param event 待发布的领域事件
     */
    protected void raiseEvent(DomainEvent event) {
        this.events.add(event);
    }

    /**
     * 清空所有未提交的领域事件。
     */
    protected void clear() {
        this.events.clear();
    }

    /**
     * 获取所有尚未提交的领域事件列表。
     *
     * @return 未提交领域事件的不可变副本
     */
    public List<DomainEvent> getUncommittedDomainEvents() {
        return List.copyOf(this.events);
    }
}
