package dev.jianmu.workflow.el;

import dev.jianmu.workflow.aggregate.parameter.Parameter;

/**
 * 表达式计算结果，属于 workflow-core 模块表达式语言层。
 * <p>
 * 封装表达式计算的结果，包含计算是否成功、结果值和错误信息。
 * 计算成功时可通过 {@link #getValue()} 获取参数值；
 * 计算失败时可通过 {@link #getFailureMessage()} 获取错误信息。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface EvaluationResult {
    /**
     * @return the (raw) expression as string
     */
    String getExpression();

    /**
     * 判断表达式计算是否失败。
     *
     * @return 若计算失败返回true，否则返回false
     */
    boolean isFailure();

    /**
     * 获取计算结果值。
     *
     * @return 计算结果参数值
     */
    Parameter<?> getValue();

    /**
     * 获取错误信息。
     *
     * @return 错误信息字符串
     */
    String getFailureMessage();
}
