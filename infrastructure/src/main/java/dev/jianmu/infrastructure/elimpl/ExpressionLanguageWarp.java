package dev.jianmu.infrastructure.elimpl;

import dev.jianmu.el.El;
import dev.jianmu.workflow.el.EvaluationContext;
import dev.jianmu.workflow.el.EvaluationResult;
import dev.jianmu.workflow.el.Expression;
import dev.jianmu.workflow.el.ExpressionLanguage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 表达式引擎包装类
 * <p>
 * 属于 infrastructure 模块 elimpl 子包，实现 {@link ExpressionLanguage} 接口。
 * 封装建木表达式引擎（El），提供表达式解析和求值功能。
 * </p>
 *
 * @author Ethan Liu
 */
@Service
@Slf4j
public class ExpressionLanguageWarp implements ExpressionLanguage {
    /**
     * 解析表达式字符串为表达式对象
     *
     * @param expression 表达式字符串
     * @return 解析后的表达式对象
     */
    @Override
    public Expression parseExpression(String expression) {
        return new El(expression);
    }

    /**
     * 在指定上下文中求值表达式，成功返回 ElResult，失败返回 EvaluationFailure
     *
     * @param expression 表达式对象
     * @param context    求值上下文
     * @return 求值结果
     */
    @Override
    public EvaluationResult evaluateExpression(Expression expression, EvaluationContext context) {
        try {
            Object rawResult = ((El) expression).eval(context);
            return new ElResult(expression.getExpression(), rawResult);
        } catch (Exception e) {
            log.warn("表达式执行错误：{}", e.getMessage());
            return new EvaluationFailure(expression.getExpression(), e.getMessage());
        }
    }
}
