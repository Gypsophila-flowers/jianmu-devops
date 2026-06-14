package dev.jianmu.workflow.aggregate.definition;

import dev.jianmu.workflow.aggregate.process.FailureMode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 流程节点抽象基类，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 实现 {@link Node} 接口，提供节点名称、引用、描述、上下游关系、环路对、
 * 错误处理模式、任务参数和缓存等属性的默认实现。
 * 具体的节点类型（如 Start、End、AsyncTask、Condition、SwitchGateway）均继承此类。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public abstract class BaseNode implements Node {
    /** 显示名称 */
    protected String name;
    /** 唯一引用名称 */
    protected String ref;
    /** 描述 */
    protected String description;
    /** 上游节点列表 */
    protected Set<String> sources = new HashSet<>();
    /** 下游节点列表 */
    protected Set<String> targets = new HashSet<>();
    /** 环路对列表 */
    protected List<LoopPair> loopPairs;
    /** 类型 */
    protected String type;
    /** 错误处理模式，默认为SUSPEND */
    protected FailureMode failureMode = FailureMode.SUSPEND;
    /** 节点元数据快照 */
    protected String metadata;
    /** 参数列表 */
    protected Set<TaskParameter> taskParameters;
    /** 缓存 */
    protected List<TaskCache> taskCaches;

    /**
     * 保护构造方法，供子类调用。
     */
    protected BaseNode() {
    }

    /**
     * 设置错误处理模式。
     *
     * @param failureMode 错误处理模式
     */
    @Override
    public void setFailureMode(FailureMode failureMode) {
        this.failureMode = failureMode;
    }

    /**
     * 设置上游节点引用集合。
     *
     * @param sources 上游节点引用名称集合
     */
    @Override
    public void setSources(Set<String> sources) {
        this.sources = Set.copyOf(sources);
    }

    /**
     * 设置下游节点引用集合。
     *
     * @param targets 下游节点引用名称集合
     */
    @Override
    public void setTargets(Set<String> targets) {
        this.targets = Set.copyOf(targets);
    }

    /**
     * 设置环路对列表。
     *
     * @param loopPairs 环路对列表
     */
    @Override
    public void setLoopPairs(List<LoopPair> loopPairs) {
        this.loopPairs = loopPairs;
    }

    /**
     * 增加上游节点引用。
     *
     * @param source 上游节点引用名称
     */
    @Override
    public void addSource(String source) {
        this.sources.add(source);
    }

    /**
     * 增加下游节点引用。
     *
     * @param target 下游节点引用名称
     */
    @Override
    public void addTarget(String target) {
        this.targets.add(target);
    }

    /**
     * 增加环路对，若已存在相同源和目标的环路对则不重复添加。
     *
     * @param loopPair 环路对
     */
    @Override
    public void addLoopPair(LoopPair loopPair) {
        if (loopPairs == null) {
            this.loopPairs = new ArrayList<>();
        }
        var checked = loopPairs.stream()
                .filter(l -> l.getSource().equals(loopPair.getSource()) && l.getTarget().equals(loopPair.getTarget()))
                .count();
        if (checked > 0) {
            return;
        }
        this.loopPairs.add(loopPair);
    }

    /**
     * 获取节点显示名称。
     *
     * @return 节点显示名称
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * 获取节点唯一引用名称。
     *
     * @return 节点唯一引用名称
     */
    @Override
    public String getRef() {
        return ref;
    }

    /**
     * 获取节点描述。
     *
     * @return 节点描述
     */
    @Override
    public String getDescription() {
        return description;
    }

    /**
     * 获取节点类型。
     *
     * @return 节点类型字符串
     */
    @Override
    public String getType() {
        return this.type;
    }

    /**
     * 获取错误处理模式。
     *
     * @return 错误处理模式
     */
    @Override
    public FailureMode getFailureMode() {
        return this.failureMode;
    }

    /**
     * 获取节点元数据快照。
     *
     * @return 节点元数据快照字符串
     */
    @Override
    public String getMetadata() {
        return this.metadata;
    }

    /**
     * 获取上游节点引用集合的不可变副本。
     *
     * @return 上游节点引用名称集合
     */
    @Override
    public Set<String> getSources() {
        return Set.copyOf(this.sources);
    }

    /**
     * 获取下游节点引用集合的不可变副本。
     *
     * @return 下游节点引用名称集合
     */
    @Override
    public Set<String> getTargets() {
        return Set.copyOf(this.targets);
    }

    /**
     * 获取环路对列表，若为null则返回空列表。
     *
     * @return 环路对列表
     */
    @Override
    public List<LoopPair> getLoopPairs() {
        if (loopPairs == null) {
            return new ArrayList<>();
        }
        return loopPairs;
    }

    /**
     * 获取任务参数集合。
     *
     * @return 任务参数集合
     */
    @Override
    public Set<TaskParameter> getTaskParameters() {
        return taskParameters;
    }

    /**
     * 设置任务参数集合。
     *
     * @param taskParameters 任务参数集合
     */
    @Override
    public void setTaskParameters(Set<TaskParameter> taskParameters) {
        this.taskParameters = taskParameters;
    }

    /**
     * 获取任务缓存列表。
     *
     * @return 任务缓存列表
     */
    @Override
    public List<TaskCache> getTaskCaches() {
        return this.taskCaches;
    }

    /**
     * 设置任务缓存列表。
     *
     * @param taskCaches 任务缓存列表
     */
    @Override
    public void setTaskCaches(List<TaskCache> taskCaches) {
        this.taskCaches = taskCaches;
    }
}
