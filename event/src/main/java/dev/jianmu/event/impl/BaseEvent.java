package dev.jianmu.event.impl;

import dev.jianmu.event.Event;
import lombok.Getter;

/**
 * 事件基类，属于event模块。
 * <p>
 * 提供 {@link Event} 接口的默认实现，为所有具体事件提供公共属性：
 * 事件名称（取自类简单名称）和事件时间戳。
 * 默认以事件类的简单名称作为事件主题。
 * </p>
 *
 * @author jianmu
 */
@Getter
public abstract class BaseEvent implements Event {

    /**
     * 事件名称，取自当前类的简单名称。
     */
    private final String eventName = this.getClass().getSimpleName();

    /**
     * 事件创建时间戳（毫秒）。
     */
    private final long timestamp = System.currentTimeMillis();

    /**
     * 获取事件主题。
     * <p>
     * 默认以事件类的简单名称作为主题，用于事件的发布与订阅路由。
     * </p>
     *
     * @return 事件主题，即事件类的简单名称
     */
    @Override
    public String getTopic() {
        return this.eventName;
    }
}
