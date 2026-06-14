package dev.jianmu.workflow.aggregate.process;

/**
 * 任务运行实例状态枚举，属于 workflow-core 模块流程运行聚合。
 * <p>
 * 定义异步任务实例的所有可能状态：
 * <ul>
 *   <li>INIT - 初始化</li>
 *   <li>WAITING - 等待中</li>
 *   <li>RUNNING - 运行中</li>
 *   <li>SUSPENDED - 已挂起</li>
 *   <li>SKIPPED - 已跳过</li>
 *   <li>FAILED - 已失败</li>
 *   <li>IGNORED - 已忽略</li>
 *   <li>SUCCEEDED - 已成功</li>
 * </ul>
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public enum TaskStatus {
    INIT,
    WAITING,
    RUNNING,
    SUSPENDED,
    SKIPPED,
    FAILED,
    IGNORED,
    SUCCEEDED
}
