package dev.jianmu.workflow.aggregate;

import dev.jianmu.workflow.event.DomainEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 聚合根基类，属于 workflow-core 模块聚合层。
 * <p>
 * 提供领域事件的收集与提交能力，所有聚合根均需继承此类。
 * 聚合根通过 {@link #raiseEvent(DomainEvent)} 方法发布领域事件，
 * 外部可通过 {@link #getUncommittedDomainEvents()} 获取尚未提交的事件列表。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-03-25
 */
public class AggregateRoot {
    /** 未提交的领域事件列表 */
    private final List<DomainEvent> events = new ArrayList<>();

    /**
     * 发布领域事件，将事件添加到内部事件列表中。
     *
     * @param event 待发布的领域事件
     */
    protected void raiseEvent(DomainEvent event) {
        this.events.add(event);
    }

    /**
     * 清空所有未提交的领域事件。
     */
    public void clear() {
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
