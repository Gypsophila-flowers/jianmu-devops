package dev.jianmu.workflow.aggregate.process;

/**
 * 流程运行实例状态枚举，属于 workflow-core 模块流程运行聚合。
 * <p>
 * 定义流程实例的所有可能状态：
 * <ul>
 *   <li>INIT - 初始化</li>
 *   <li>RUNNING - 运行中</li>
 *   <li>SUSPENDED - 已挂起</li>
 *   <li>TERMINATED - 已终止</li>
 *   <li>FINISHED - 已结束</li>
 * </ul>
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public enum ProcessStatus {
    INIT,
    RUNNING,
    SUSPENDED,
    TERMINATED,
    FINISHED
}
