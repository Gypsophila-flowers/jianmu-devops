package dev.jianmu.workflow.aggregate.definition;

import dev.jianmu.workflow.aggregate.process.FailureMode;

import java.util.List;
import java.util.Set;

/**
 * 流程节点接口，属于 workflow-core 模块流程定义聚合。
 * <p>
 * 定义流程中所有节点类型的公共行为，包括节点的名称、引用、类型、上下游关系、
 * 环路对、任务参数和缓存等属性。具体的节点实现包括开始节点、结束节点、
 * 异步任务节点和网关节点等。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface Node {
    /**
     * 获取节点显示名称。
     *
     * @return 节点显示名称
     */
    String getName();

    /**
     * 获取节点唯一引用名称。
     *
     * @return 节点唯一引用名称
     */
    String getRef();

    /**
     * 获取节点描述。
     *
     * @return 节点描述
     */
    String getDescription();

    /**
     * 获取节点类型。
     *
     * @return 节点类型字符串
     */
    String getType();

    /**
     * 设置错误处理模式。
     *
     * @param failureMode 错误处理模式
     */
    void setFailureMode(FailureMode failureMode);

    /**
     * 获取错误处理模式。
     *
     * @return 错误处理模式
     */
    FailureMode getFailureMode();

    /**
     * 获取节点元数据快照。
     *
     * @return 节点元数据快照字符串
     */
    String getMetadata();

    /**
     * 获取上游节点引用集合。
     *
     * @return 上游节点引用名称集合
     */
    Set<String> getSources();

    /**
     * 获取下游节点引用集合。
     *
     * @return 下游节点引用名称集合
     */
    Set<String> getTargets();

    /**
     * 获取环路对列表。
     *
     * @return 环路对列表
     */
    List<LoopPair> getLoopPairs();

    /**
     * 设置上游节点引用集合。
     *
     * @param sources 上游节点引用名称集合
     */
    void setSources(Set<String> sources);

    /**
     * 设置下游节点引用集合。
     *
     * @param targets 下游节点引用名称集合
     */
    void setTargets(Set<String> targets);

    /**
     * 设置环路对列表。
     *
     * @param loopPairs 环路对列表
     */
    void setLoopPairs(List<LoopPair> loopPairs);

    /**
     * 增加上游节点引用。
     *
     * @param source 上游节点引用名称
     */
    void addSource(String source);

    /**
     * 增加下游节点引用。
     *
     * @param target 下游节点引用名称
     */
    void addTarget(String target);

    /**
     * 增加环路对。
     *
     * @param loopPair 环路对
     */
    void addLoopPair(LoopPair loopPair);

    /**
     * 获取任务参数集合。
     *
     * @return 任务参数集合
     */
    Set<TaskParameter> getTaskParameters();

    /**
     * 设置任务参数集合。
     *
     * @param taskParameters 任务参数集合
     */
    void setTaskParameters(Set<TaskParameter> taskParameters);

    /**
     * 获取任务缓存列表。
     *
     * @return 任务缓存列表
     */
    List<TaskCache> getTaskCaches();

    /**
     * 设置任务缓存列表。
     *
     * @param taskCaches 任务缓存列表
     */
    void setTaskCaches(List<TaskCache> taskCaches);
}
