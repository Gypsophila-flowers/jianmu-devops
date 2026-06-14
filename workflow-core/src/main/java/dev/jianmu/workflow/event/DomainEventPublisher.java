package dev.jianmu.workflow.event;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 领域事件发布者，属于 workflow-core 模块事件层。
 * <p>
 * 提供领域事件的订阅和发布功能，使用基于事件类型的发布-订阅模式。
 * 内部使用 {@link ConcurrentHashMap} 存储事件类型与订阅者的映射关系，保证线程安全。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public class DomainEventPublisher {
    /** 事件类型与订阅者列表的映射 */
    private static ConcurrentHashMap<Class<? extends DomainEvent>, List<DomainEventSubscriber<? extends DomainEvent>>> subscriberMap
            = new ConcurrentHashMap<>();


    /**
     * 订阅指定类型的领域事件。
     *
     * @param domainEventClazz 领域事件的Class对象
     * @param subscriber       事件订阅者
     * @param <T>              领域事件类型
     */
    public synchronized static <T extends DomainEvent> void subscribe(Class<T> domainEventClazz, DomainEventSubscriber<T> subscriber) {
        List<DomainEventSubscriber<? extends DomainEvent>> domainEventSubscribers = subscriberMap.get(domainEventClazz);
        if (domainEventSubscribers == null) {
            domainEventSubscribers = new ArrayList<>();
        }
        domainEventSubscribers.add(subscriber);
        subscriberMap.put(domainEventClazz, domainEventSubscribers);
    }

    /**
     * 发布领域事件，通知所有订阅该事件类型的订阅者。
     *
     * @param domainEvent 待发布的领域事件
     * @param <T>         领域事件类型
     * @throws IllegalArgumentException 若领域事件为null
     */
    @SuppressWarnings("unchecked")
    public static <T extends DomainEvent> void publish(final T domainEvent) {
        if (domainEvent == null) {
            throw new IllegalArgumentException("domain event is null");
        }
        List<DomainEventSubscriber<? extends DomainEvent>> subscribers = subscriberMap.get(domainEvent.getClass());
        if (subscribers != null && !subscribers.isEmpty()) {
            for (DomainEventSubscriber subscriber : subscribers) {
                subscriber.handle(domainEvent);
            }
        }
    }
}
