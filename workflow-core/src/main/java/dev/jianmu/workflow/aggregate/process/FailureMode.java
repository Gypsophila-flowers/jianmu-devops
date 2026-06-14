package dev.jianmu.workflow.aggregate.process;

/**
 * 失败处理模式枚举，属于 workflow-core 模块流程运行聚合。
 * <p>
 * 定义任务失败时的处理策略：
 * <ul>
 *   <li>IGNORE - 忽略失败，继续执行</li>
 *   <li>SUSPEND - 挂起流程，等待人工处理</li>
 * </ul>
 * </p>
 *
 * @author Ethan Liu
 * @since 2022-04-09
 */
public enum FailureMode {
    IGNORE,
    SUSPEND
}
