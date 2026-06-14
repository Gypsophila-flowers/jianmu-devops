package dev.jianmu.task.event;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 领域事件接口，属于 task-core 模块。
 * <p>
 * 定义领域事件的核心契约，所有领域事件必须提供事件触发时间和事件唯一标识。
 * 继承 {@link Serializable} 以支持事件的序列化与传输。
 * </p>
 *
 * @author Ethan Liu
 */
public interface DomainEvent extends Serializable {
    /**
     * 获取事件触发时间
     *
     * @return 事件触发时间
     */
    LocalDateTime getOccurredTime();

    /**
     * 获取事件唯一标识
     *
     * @return 事件唯一标识
     */
    String getIdentify();
}
