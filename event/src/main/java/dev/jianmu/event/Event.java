package dev.jianmu.event;

/**
 * 事件接口，属于event模块。
 * <p>
 * 定义事件的基本契约，所有事件必须实现此接口并提供事件主题（Topic），
 * 用于事件的发布与订阅路由。
 * </p>
 *
 * @author jianmu
 */
public interface Event {

    /**
     * 获取事件主题。
     * <p>
     * 事件主题用于标识事件类型，发布者和订阅者通过主题进行匹配。
     * </p>
     *
     * @return 事件主题字符串
     */
    String getTopic();
}
