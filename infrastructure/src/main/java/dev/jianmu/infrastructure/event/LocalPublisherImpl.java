package dev.jianmu.infrastructure.event;

import dev.jianmu.event.Event;
import dev.jianmu.event.Publisher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 本地事件发布实现
 * <p>
 * 属于 infrastructure 模块 event 子包，当事件类型配置为 "local" 时生效（默认）。
 * 通过 Spring ApplicationEventPublisher 在本地发布事件。
 * </p>
 *
 * @author Daihw
 */
@Component
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "local", matchIfMissing = true)
public class LocalPublisherImpl implements Publisher {
    /** Spring 应用事件发布器 */
    private final ApplicationEventPublisher publisher;

    /**
     * 构造本地事件发布器
     *
     * @param publisher Spring 应用事件发布器
     */
    public LocalPublisherImpl(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    /**
     * 通过 Spring ApplicationEventPublisher 在本地发布事件
     *
     * @param event 待发布的事件
     */
    @Override
    public void publish(Event event) {
        this.publisher.publishEvent(event);
    }
}
