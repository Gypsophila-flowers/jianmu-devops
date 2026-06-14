package dev.jianmu.workflow.service;

import dev.jianmu.workflow.aggregate.definition.LoopPair;
import dev.jianmu.workflow.aggregate.definition.Start;
import dev.jianmu.workflow.aggregate.definition.Workflow;
import dev.jianmu.workflow.aggregate.process.AsyncTaskInstance;
import dev.jianmu.workflow.aggregate.process.TaskStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程定义领域服务，属于 workflow-core 模块服务层。
 * <p>
 * 提供流程节点激活和跳过的业务规则判断逻辑，
 * 包括串行并发汇聚检查、环路检测、上游任务完成状态判断等。
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-03-08
 */
public class WorkflowDomainService {
    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(WorkflowDomainService.class);

    /**
     * 判断指定节点是否可以被激活。
     * <p>
     * 根据上游任务的完成状态和环路检测结果，判断当前节点是否满足激活条件。
     * 串行并发汇聚检查：确保当前节点版本号不高于发送者节点版本号。
     * 上游任务完成检查：所有上游任务必须已完成（成功、失败、忽略或跳过）。
     * 环路检测：当上游任务未全部完成时，若环路下游任务均不在运行状态，仍可激活。
     * </p>
     *
     * @param nodeRef              待激活节点的引用名称
     * @param sender               事件发送者节点引用名称
     * @param workflow             流程定义
     * @param asyncTaskInstances   异步任务实例列表
     * @return 若节点可被激活返回true，否则返回false
     */
    public boolean canActivateNode(String nodeRef, String sender, Workflow workflow, List<AsyncTaskInstance> asyncTaskInstances) {
        var node = workflow.findNode(nodeRef);
        var senderNode = workflow.findNode(sender);
        if (!(senderNode instanceof Start)) {
            var loopSource = node.getLoopPairs().stream()
                    .map(LoopPair::getSource)
                    .filter(source -> source.equals(sender))
                    .count();
            var sourceTask = asyncTaskInstances.stream()
                    .filter(t -> t.getAsyncTaskRef().equals(sender))
                    .findFirst().orElseThrow(() -> new RuntimeException("未找到事件发送节点任务"));
            var nodeTask = asyncTaskInstances.stream()
                    .filter(t -> t.getAsyncTaskRef().equals(nodeRef))
                    .findFirst().orElseThrow(() -> new RuntimeException("未找到待激活节点任务"));
            if (loopSource == 0) {
                if (nodeTask.getVersion() >= sourceTask.getVersion()) {
                    logger.warn("非环路: 当前节点已执行，不触发激活事件");
                    return false;
                }
            } else {
                if (nodeTask.getVersion() > sourceTask.getVersion()) {
                    logger.warn("环路: 当前节点已执行，不触发激活事件");
                    return false;
                }
            }
        }
        var loopTargets = node.getLoopPairs().stream()
                .filter(loopPair -> !loopPair.getSource().equals(sender))
                .map(LoopPair::getTarget)
                .collect(Collectors.toList());
        long loop = asyncTaskInstances.stream()
                .filter(t -> loopTargets.contains(t.getAsyncTaskRef()))
                .filter(t -> !t.getStatus().equals(TaskStatus.RUNNING))
                .count();
        List<String> refList = workflow.findNodes(nodeRef);
        List<String> instanceList = asyncTaskInstances.stream()
                .map(AsyncTaskInstance::getAsyncTaskRef)
                .collect(Collectors.toList());
        instanceList.retainAll(refList);
        var completedSources = asyncTaskInstances.stream()
                .filter(t -> refList.contains(t.getAsyncTaskRef()) &&
                        (
                                t.getStatus().equals(TaskStatus.FAILED)
                                        || t.getStatus().equals(TaskStatus.SUCCEEDED)
                                        || t.getStatus().equals(TaskStatus.IGNORED)
                                        || t.getStatus().equals(TaskStatus.SKIPPED)
                        ))
                .collect(Collectors.toList());
        logger.info("当前节点{}上游Task数量为{}", nodeRef, refList.size());
        logger.info("当前节点{}上游Task已完成数量为{}", nodeRef, completedSources.size());
        if (completedSources.size() < refList.size()) {
            logger.info("当前节点{}上游任务执行完成数量{}小于上游任务总数{}", nodeRef, completedSources.size(), refList.size());
            if (loopTargets.size() > 0 && loop == loopTargets.size()) {
                logger.info("环路检测: 环路对下游数量为{}, 未执行状态的任务数量为{}, 可以继续触发", loopTargets.size(), loop);
                return true;
            }
            return false;
        }
        return true;
    }

    /**
     * 判断指定节点的上游任务是否具有相同的执行次数。
     * <p>
     * 若上游任务存在不同执行次数的节点，则返回false，表示不能跳过。
     * </p>
     *
     * @param nodeRef            节点引用名称
     * @param workflow           流程定义
     * @param asyncTaskInstances 异步任务实例列表
     * @return 若上游任务执行次数相同返回true，否则返回false
     */
    public boolean hasSameSerialNo(String nodeRef, Workflow workflow, List<AsyncTaskInstance> asyncTaskInstances) {
        List<String> refList = workflow.findNodes(nodeRef);
        List<String> instanceList = asyncTaskInstances.stream()
                .map(AsyncTaskInstance::getAsyncTaskRef)
                .collect(Collectors.toList());
        instanceList.retainAll(refList);
        var sources = asyncTaskInstances.stream()
                .filter(t -> refList.contains(t.getAsyncTaskRef()))
                .collect(Collectors.toList());
        var sets = sources.stream()
                .map(AsyncTaskInstance::getSerialNo)
                .collect(Collectors.toSet())
                .size();
        return sets <= 1;
    }

    /**
     * 判断指定节点是否可以被跳过。
     * <p>
     * 根据上游任务的跳过状态和环路检测结果，判断当前节点是否满足跳过条件。
     * 当上游所有非网关任务均已跳过，且上游网关均已跳过当前节点时，当前节点可跳过。
     * </p>
     *
     * @param nodeRef              待跳过节点的引用名称
     * @param sender               事件发送者节点引用名称
     * @param workflow             流程定义
     * @param asyncTaskInstances   异步任务实例列表
     * @return 若节点可被跳过返回true，否则返回false
     */
    public boolean canSkipNode(String nodeRef, String sender, Workflow workflow, List<AsyncTaskInstance> asyncTaskInstances) {
        var node = workflow.findNode(nodeRef);
        var loopTargets = node.getLoopPairs().stream()
                .filter(loopPair -> !loopPair.getSource().equals(sender))
                .map(LoopPair::getTarget)
                .collect(Collectors.toList());
        long loop = asyncTaskInstances.stream()
                .filter(t -> loopTargets.contains(t.getAsyncTaskRef()))
                .filter(t -> t.getStatus().equals(TaskStatus.INIT))
                .count();
        if (!this.hasSameSerialNo(nodeRef, workflow, asyncTaskInstances)) {
            logger.info("上游节点执行次数不同，检测下游环路");
            if (loopTargets.size() == 0) {
                logger.info("不存在环路，不能跳过");
                return false;
            }
            if (loop == loopTargets.size()) {
                logger.info("环路检测: 环路对下游数量为{}, 未执行状态的任务数量为{}, 可以跳过", loopTargets.size(), loop);
                return true;
            }
        }
        List<String> refList = workflow.findNodesWithoutGateway(nodeRef);
        List<String> gatewayRefs = workflow.findGateWay(nodeRef);
        List<String> instanceList = asyncTaskInstances.stream()
                .map(AsyncTaskInstance::getAsyncTaskRef)
                .collect(Collectors.toList());
        instanceList.retainAll(refList);
        instanceList.retainAll(gatewayRefs);
        var sources = asyncTaskInstances.stream()
                .filter(t -> refList.contains(t.getAsyncTaskRef()))
                .collect(Collectors.toList());
        var gatewaySources = asyncTaskInstances.stream()
                .filter(t -> gatewayRefs.contains(t.getAsyncTaskRef()))
                .collect(Collectors.toList());
        long taskSkipped = sources.stream()
                .filter(t -> t.getStatus().equals(TaskStatus.SKIPPED))
                .count();
        long gatewaySkipped = gatewaySources.stream()
                .filter(t -> !t.getStatus().equals(TaskStatus.INIT))
                .filter(t -> !t.isNextTarget(nodeRef))
                .count();
        logger.info("当前节点{}上游Task数量为{}", nodeRef, refList.size());
        logger.info("当前节点{}上游Task已跳过数量为{}", nodeRef, taskSkipped);
        logger.info("当前节点{}上游Gateway数量为{}", nodeRef, gatewaySources.size());
        logger.info("当前节点{}上游Gateway已跳过数量为{}", nodeRef, gatewaySkipped);
        var skipped = taskSkipped + gatewaySkipped;
        if (skipped < (refList.size() + gatewaySources.size())) {
            logger.info("当前节点{}上游节点已跳过数量{}小于上游节点总数{}，不能跳过", nodeRef, skipped, refList.size() + gatewaySources.size());
            return false;
        }
        return true;
    }
}
