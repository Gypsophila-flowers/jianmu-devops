package dev.jianmu.workflow.event;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 领域事件接口，属于 workflow-core 模块事件层。
 * <p>
 * 所有领域事件的顶层接口，定义事件的基本行为：获取触发时间和唯一标识。
 * 领域事件用于聚合根之间的解耦通信。
 * </p>
 */
public interface DomainEvent extends Serializable {
    /**
     * 获取事件触发时间。
     *
     * @return 事件触发时间
     */
    LocalDateTime getOccurredTime();

    /**
     * 获取事件唯一标识。
     *
     * @return 事件唯一标识字符串
     */
    String getIdentify();
}
