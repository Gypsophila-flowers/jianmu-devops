package dev.jianmu.workflow.event;

/**
 * 领域事件订阅者接口，属于 workflow-core 模块事件层。
 * <p>
 * 定义领域事件的订阅处理行为，实现此接口的类可注册到
 * {@link DomainEventPublisher} 中接收特定类型的领域事件。
 * </p>
 *
 * @param <T> 订阅的领域事件类型
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface DomainEventSubscriber<T extends DomainEvent> {
    /**
     * 处理接收到的领域事件。
     *
     * @param event 领域事件
     */
    void handle(T event);
}
