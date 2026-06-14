package dev.jianmu.workflow.el;

/**
 * 表达式语言服务接口，属于 workflow-core 模块表达式语言层。
 * <p>
 * 定义表达式解析和计算的核心接口，提供表达式的解析与求值功能。
 * 实现类负责具体的表达式语言解析和计算逻辑。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface ExpressionLanguage {
    /**
     * 解析表达式字符串为表达式对象。
     *
     * @param expression 表达式字符串
     * @return 解析后的表达式对象
     */
    Expression parseExpression(String expression);

    /**
     * 在指定上下文中计算表达式的值。
     *
     * @param expression 已解析的表达式对象
     * @param context    表达式计算上下文
     * @return 表达式计算结果
     */
    EvaluationResult evaluateExpression(Expression expression, EvaluationContext context);
}
