package dev.jianmu.infrastructure.event;

import dev.jianmu.event.Event;
import dev.jianmu.event.Publisher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis 事件发布实现
 * <p>
 * 属于 infrastructure 模块 event 子包，当事件类型配置为 "redis" 时生效。
 * 通过 RedisTemplate 将事件消息发布到对应的 Redis 主题。
 * </p>
 *
 * @author Daihw
 */
@Component
@ConditionalOnProperty(prefix = "jianmu.event", name = "type", havingValue = "redis")
public class RedisPublisherImpl implements Publisher {
    /** Redis 模板，用于发布消息 */
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 构造 Redis 事件发布器
     *
     * @param redisTemplate Redis 模板
     */
    public RedisPublisherImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 通过 Redis 将事件消息发布到对应的主题
     *
     * @param event 待发布的事件
     */
    @Override
    public void publish(Event event) {
        this.redisTemplate.convertAndSend(event.getTopic(), event);
    }
}
