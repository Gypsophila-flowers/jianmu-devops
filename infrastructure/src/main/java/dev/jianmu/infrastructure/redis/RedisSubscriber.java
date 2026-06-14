package dev.jianmu.infrastructure.redis;

import dev.jianmu.event.Event;
import dev.jianmu.event.Subscriber;
import dev.jianmu.infrastructure.jackson2.JsonUtil;

import java.lang.reflect.Method;

/**
 * Redis 订阅者接口
 * <p>
 * 属于 infrastructure 模块 redis 子包，扩展自 {@link Subscriber}，
 * 提供 Redis 消息订阅能力。通过反射自动将 JSON 消息反序列化为对应的事件类型，
 * 并调用 {@code subscribe} 方法进行处理。
 * </p>
 *
 * @param <E> 事件类型，必须继承自 {@link Event}
 * @author Daihw
 */
public interface RedisSubscriber<E extends Event> extends Subscriber<E> {
    /**
     * 接收 Redis 消息并反序列化后分发给 subscribe 方法
     *
     * @param message Redis 推送的 JSON 格式消息
     */
    default void receiveMessage(String message) {
        Class<?> cla = null;
        for (Method method : this.getClass().getMethods()) {
            if (method.getName().equals("subscribe")) {
                cla = method.getParameterTypes()[0];
                break;
            }
        }
        assert cla != null;
        var event = JsonUtil.stringToJson(message, cla);
        this.subscribe((E) event);
    }
}
