package dev.jianmu.workflow.event.process;

import dev.jianmu.workflow.event.DomainEvent;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 异步任务实例事件基类，属于 workflow-core 模块事件层。
 * <p>
 * 实现 {@link DomainEvent} 接口，作为所有异步任务实例相关事件的父类。
 * 包含流程定义引用、版本、流程实例ID、触发器ID、异步任务实例ID、节点引用和节点类型等公共属性。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-01-02
 */
public class AsyncTaskInstanceEvent implements DomainEvent {
    /** 触发时间 */
    private final LocalDateTime occurredTime;
    /** 事件唯一ID */
    private final String identify;

    /** 事件名称，默认为类名 */
    private final String name = this.getClass().getSimpleName();
    /** 流程定义唯一引用名称 */
    protected String workflowRef;
    /** 流程定义版本 */
    protected String workflowVersion;
    /** 流程实例ID */
    protected String workflowInstanceId;
    /** 触发器ID */
    protected String triggerId;
    /** 异步任务实例ID */
    protected String asyncTaskInstanceId;
    /** 节点唯一引用名称 */
    protected String nodeRef;
    /** 节点类型 */
    protected String nodeType;

    /**
     * 保护构造方法，初始化触发时间和唯一标识。
     */
    protected AsyncTaskInstanceEvent() {
        this.occurredTime = LocalDateTime.now();
        this.identify = UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 获取事件触发时间。
     *
     * @return 事件触发时间
     */
    @Override
    public LocalDateTime getOccurredTime() {
        return this.occurredTime;
    }

    /**
     * 获取事件唯一标识。
     *
     * @return 事件唯一标识字符串
     */
    @Override
    public String getIdentify() {
        return this.identify;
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
     * 获取触发器ID。
     *
     * @return 触发器ID
     */
    public String getTriggerId() {
        return triggerId;
    }

    /**
     * 获取异步任务实例ID。
     *
     * @return 异步任务实例ID
     */
    public String getAsyncTaskInstanceId() {
        return asyncTaskInstanceId;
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
     * 返回事件的字符串表示。
     *
     * @return 事件字符串表示
     */
    @Override
    public String toString() {
        return "AsyncTaskInstanceEvent{" +
                "occurredTime=" + occurredTime +
                ", identify='" + identify + '\'' +
                ", name='" + name + '\'' +
                ", workflowRef='" + workflowRef + '\'' +
                ", workflowVersion='" + workflowVersion + '\'' +
                ", workflowInstanceId='" + workflowInstanceId + '\'' +
                ", triggerId='" + triggerId + '\'' +
                ", asyncTaskInstanceId='" + asyncTaskInstanceId + '\'' +
                ", nodeRef='" + nodeRef + '\'' +
                ", nodeType='" + nodeType + '\'' +
                '}';
    }
}
