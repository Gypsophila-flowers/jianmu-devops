package dev.jianmu.event;

/**
 * 事件订阅者接口，属于event模块。
 * <p>
 * 定义事件订阅的基本契约，订阅者通过实现此接口来接收并处理特定类型的事件。
 * 泛型参数用于约束订阅者所能处理的事件类型。
 * </p>
 *
 * @param <E> 订阅者所处理的事件类型，必须继承自 {@link Event}
 * @author jianmu
 */
public interface Subscriber<E extends Event> {

    /**
     * 订阅并处理事件。
     * <p>
     * 当事件总线分发匹配类型的事件时，会调用此方法进行事件处理。
     * </p>
     *
     * @param event 接收到的事件对象
     */
    void subscribe(E event);
}
