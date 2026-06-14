package dev.jianmu.task.service;

import dev.jianmu.task.aggregate.InstanceStatus;
import dev.jianmu.task.aggregate.TaskInstance;

import java.util.List;

/**
 * 任务实例领域服务，属于 task-core 模块。
 * <p>
 * 提供跨聚合根的任务实例领域逻辑，主要负责任务运行状态的检查与校验，
 * 确保业务规则的一致性。当前实现包含运行中任务的重复触发检查逻辑。
 * </p>
 *
 * @author Ethan Liu
 */
public class InstanceDomainService {

    /**
     * 检查任务实例列表中是否存在正在运行中的任务。
     * <p>
     * 遍历给定的任务实例列表，如果发现任何一个任务处于 INIT、WAITING 或 RUNNING 状态，
     * 则抛出运行时异常，阻止重复触发。
     * </p>
     *
     * @param taskInstances 待检查的任务实例列表
     * @throws RuntimeException 如果存在正在运行中的任务，抛出"已有任务运行中，不能重复触发"异常
     */
    public void runningCheck(List<TaskInstance> taskInstances) {
        if (taskInstances.size() > 0) {
            boolean isRunning = taskInstances.stream()
                    .anyMatch(instance ->
                            instance.getStatus().equals(InstanceStatus.INIT) ||
                            instance.getStatus().equals(InstanceStatus.WAITING) ||
                                    instance.getStatus().equals(InstanceStatus.RUNNING)
                    );
            if (isRunning) {
                throw new RuntimeException("已有任务运行中，不能重复触发");
            }
        }
    }
}
