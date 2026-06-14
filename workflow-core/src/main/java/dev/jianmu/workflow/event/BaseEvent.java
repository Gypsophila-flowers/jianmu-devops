package dev.jianmu.workflow.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 领域事件抽象基类，属于 workflow-core 模块事件层。
 * <p>
 * 实现 {@link DomainEvent} 接口，提供事件的公共属性：触发时间、唯一标识、事件名称、
 * 流程定义引用、流程版本、流程实例ID、触发器ID、节点引用、节点类型和任务外部ID。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public abstract class BaseEvent implements DomainEvent {
    /** 触发时间 */
    private LocalDateTime occurredTime;
    /** 事件唯一ID */
    private String identify;

    /** 事件名称，默认为类名 */
    private String name = this.getClass().getSimpleName();
    /** 流程定义唯一引用名称 */
    protected String workflowRef;
    /** 流程定义版本 */
    protected String workflowVersion;
    /** 流程实例ID */
    protected String workflowInstanceId;
    /** 触发器ID */
    protected String triggerId;
    /** 节点唯一引用名称 */
    protected String nodeRef;
    /** 节点类型 */
    protected String nodeType;
    /** 任务外部ID */
    protected String externalId;

    /**
     * 保护构造方法，初始化触发时间和唯一标识。
     */
    protected BaseEvent() {
        this.occurredTime = LocalDateTime.now();
        // TODO 暂时使用UUID的值
        this.identify = UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 获取事件触发时间。
     *
     * @return 事件触发时间
     */
    @Override
    public LocalDateTime getOccurredTime() {
        return occurredTime;
    }

    /**
     * 获取事件唯一标识。
     *
     * @return 事件唯一标识字符串
     */
    @Override
    public String getIdentify() {
        return identify;
    }

    /**
     * 获取事件名称。
     *
     * @return 事件名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取流程定义唯一引用名称。
     *
     * @return 流程定义引用名称
     */
    public String getWorkflowRef() {
        return workflowRef;
    }

    /**
     * 获取流程定义版本。
     *
     * @return 流程定义版本
     */
    public String getWorkflowVersion() {
        return workflowVersion;
    }

    /**
     * 获取流程实例ID。
     *
     * @return 流程实例ID
     */
    public String getWorkflowInstanceId() {
        return workflowInstanceId;
    }

    /**
     * 获取节点唯一引用名称。
     *
     * @return 节点引用名称
     */
    public String getNodeRef() {
        return nodeRef;
    }

    /**
     * 获取节点类型。
     *
     * @return 节点类型
     */
    public String getNodeType() {
        return nodeType;
    }

    /**
     * 获取触发器ID。
     *
     * @return 触发器ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取任务外部ID。
     *
     * @return 任务外部ID
     */
    public String getExternalId() {
        return externalId;
    }

    /**
     * 返回事件的字符串表示。
     *
     * @return 事件字符串表示
     */
    @Override
    public String toString() {
        return "BaseEvent{" +
                "occurredTime=" + occurredTime +
                ", identify='" + identify + '\'' +
                ", name='" + name + '\'' +
                ", workflowRef='" + workflowRef + '\'' +
                ", workflowVersion='" + workflowVersion + '\'' +
                ", workflowInstanceId='" + workflowInstanceId + '\'' +
                ", triggerId='" + triggerId + '\'' +
                ", nodeRef='" + nodeRef + '\'' +
                ", nodeType='" + nodeType + '\'' +
                ", externalId='" + externalId + '\'' +
                '}';
    }
}
