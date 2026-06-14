package dev.jianmu.task.aggregate;

/**
 * 任务实例状态枚举，属于 task-core 模块。
 * <p>
 * 定义任务实例在其生命周期中的所有可能状态，包括初始化、等待、运行中、
 * 执行成功、执行失败和分发失败六种状态。
 * </p>
 *
 * @author Ethan Liu
 */
public enum InstanceStatus {
    /** 初始化状态 */
    INIT,
    /** 等待中状态 */
    WAITING,
    /** 运行中状态 */
    RUNNING,
    /** 执行成功状态 */
    EXECUTION_SUCCEEDED,
    /** 执行失败状态 */
    EXECUTION_FAILED,
    /** 分发失败状态 */
    DISPATCH_FAILED
}
