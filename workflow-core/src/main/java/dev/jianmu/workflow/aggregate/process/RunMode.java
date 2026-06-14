package dev.jianmu.workflow.aggregate.process;

/**
 * 执行方式枚举，属于 workflow-core 模块流程运行聚合。
 * <p>
 * 定义流程实例的执行方式：
 * <ul>
 *   <li>AUTO - 自动执行</li>
 *   <li>MANUALLY - 手动执行</li>
 * </ul>
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public enum RunMode {
    AUTO,
    MANUALLY
}
