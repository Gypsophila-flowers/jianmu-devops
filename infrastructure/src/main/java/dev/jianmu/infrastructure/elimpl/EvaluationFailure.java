package dev.jianmu.infrastructure.elimpl;

import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.el.EvaluationResult;

/**
 * 表达式求值失败结果
 * <p>
 * 属于 infrastructure 模块 elimpl 子包，实现 {@link EvaluationResult} 接口。
 * 封装表达式求值失败时的表达式内容和失败信息。
 * </p>
 *
 * @author Ethan Liu
 */
public class EvaluationFailure implements EvaluationResult {

    /** 失败的表达式字符串 */
    private final String expression;
    /** 失败原因描述 */
    private final String failureMessage;

    /**
     * 构造表达式求值失败结果
     *
     * @param expression      失败的表达式字符串
     * @param failureMessage  失败原因描述
     */
    public EvaluationFailure(final String expression, final String failureMessage) {
        this.expression = expression;
        this.failureMessage = failureMessage;
    }

    /**
     * 获取失败的表达式字符串
     *
     * @return 表达式字符串
     */
    @Override
    public String getExpression() {
        return this.expression;
    }

    /**
     * 判断是否为求值失败
     *
     * @return 始终返回 true，表示求值失败
     */
    @Override
    public boolean isFailure() {
        return true;
    }

    /**
     * 获取失败原因描述
     *
     * @return 失败原因描述
     */
    @Override
    public String getFailureMessage() {
        return this.failureMessage;
    }

    /**
     * 获取求值结果参数
     *
     * @return 始终返回 null，因为求值失败
     */
    @Override
    public Parameter<?> getValue() {
        return null;
    }


}
