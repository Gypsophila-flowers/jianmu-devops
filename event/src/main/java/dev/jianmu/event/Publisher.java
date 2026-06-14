package dev.jianmu.event;

/**
 * 事件发布者接口，属于event模块。
 * <p>
 * 定义事件发布的基本契约，发布者负责将事件发送到事件总线，
 * 由事件总线将事件分发给对应的订阅者。
 * </p>
 *
 * @author jianmu
 */
public interface Publisher {

    /**
     * 发布事件。
     * <p>
     * 将指定事件发布到事件总线，事件总线会根据事件主题将事件路由到对应的订阅者。
     * </p>
     *
     * @param event 要发布的事件对象
     */
    void publish(Event event);
}
