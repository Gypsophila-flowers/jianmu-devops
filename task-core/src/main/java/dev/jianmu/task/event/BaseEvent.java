package dev.jianmu.task.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 领域事件抽象基类，属于 task-core 模块。
 * <p>
 * 实现 {@link DomainEvent} 接口，提供领域事件的公共属性和基础行为，
 * 包括事件触发时间、事件唯一标识、事件名称等。所有具体的任务实例领域事件
 * 均应继承此类。子类只需关注自身特有的属性即可。
 * </p>
 *
 * @author Ethan Liu
 */
public abstract class BaseEvent implements DomainEvent {
    /** 事件触发时间 */
    private final LocalDateTime occurredTime;
    /** 事件唯一标识 */
    private final String identify;

    /** 事件名称，默认为类的简单名称 */
    private final String name = this.getClass().getSimpleName();
    /** 任务实例ID */
    protected String taskInstanceId;
    /** 任务定义唯一Key */
    protected String defKey;
    /** 流程定义上下文中的AsyncTask唯一标识 */
    protected String asyncTaskRef;
    /** 外部触发ID，流程实例唯一 */
    protected String triggerId;
    /** 外部业务ID，必须唯一 */
    protected String businessId;

    /**
     * 保护构造器，初始化事件触发时间和唯一标识
     */
    protected BaseEvent() {
        this.occurredTime = LocalDateTime.now();
        this.identify = UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 获取事件名称，默认为类的简单名称
     *
     * @return 事件名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取任务实例ID
     *
     * @return 任务实例ID
     */
    public String getTaskInstanceId() {
        return taskInstanceId;
    }

    /**
     * 获取任务定义唯一Key
     *
     * @return 任务定义Key
     */
    public String getDefKey() {
        return defKey;
    }

    /**
     * 获取流程定义上下文中的AsyncTask唯一标识
     *
     * @return AsyncTask唯一标识
     */
    public String getAsyncTaskRef() {
        return asyncTaskRef;
    }

    /**
     * 获取外部触发ID，流程实例唯一
     *
     * @return 外部触发ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取外部业务ID，必须唯一
     *
     * @return 外部业务ID
     */
    public String getBusinessId() {
        return businessId;
    }

    /**
     * 获取事件触发时间
     *
     * @return 事件触发时间
     */
    @Override
    public LocalDateTime getOccurredTime() {
        return occurredTime;
    }

    /**
     * 获取事件唯一标识
     *
     * @return 事件唯一标识
     */
    @Override
    public String getIdentify() {
        return identify;
    }

    /**
     * 返回事件的字符串表示形式，包含所有属性信息
     *
     * @return 事件的字符串表示
     */
    @Override
    public String toString() {
        return "BaseEvent{" +
                "occurredTime=" + occurredTime +
                ", identify='" + identify + '\'' +
                ", name='" + name + '\'' +
                ", taskInstanceId='" + taskInstanceId + '\'' +
                ", defKey='" + defKey + '\'' +
                ", asyncTaskRef='" + asyncTaskRef + '\'' +
                ", triggerId='" + triggerId + '\'' +
                ", businessId='" + businessId + '\'' +
                '}';
    }
}
