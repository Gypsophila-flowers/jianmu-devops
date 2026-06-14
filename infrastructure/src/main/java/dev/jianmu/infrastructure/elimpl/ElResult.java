package dev.jianmu.infrastructure.elimpl;


import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.el.EvaluationResult;

/**
 * 表达式求值成功结果
 * <p>
 * 属于 infrastructure 模块 elimpl 子包，实现 {@link EvaluationResult} 接口。
 * 封装表达式求值成功时的表达式和计算结果参数。
 * </p>
 *
 * @author Ethan Liu
 */
public class ElResult implements EvaluationResult {

    /** 表达式字符串 */
    private String expr;
    /** 表达式计算结果 */
    private Object result;

    /**
     * 构造表达式求值成功结果
     *
     * @param expr   表达式字符串
     * @param result 计算结果
     */
    public ElResult(String expr, Object result) {
        this.expr = expr;
        this.result = result;
    }

    /**
     * 获取表达式字符串
     *
     * @return 表达式字符串
     */
    @Override
    public String getExpression() {
        return this.expr;
    }

    /**
     * 判断是否为求值失败
     *
     * @return 始终返回 false，表示求值成功
     */
    @Override
    public boolean isFailure() {
        return false;
    }

    /**
     * 获取失败信息
     *
     * @return 空字符串，因为求值成功
     */
    @Override
    public String getFailureMessage() {
        return "";
    }

    /**
     * 获取求值结果参数，根据结果类型自动转换为对应的 Parameter 子类
     *
     * @return 转换后的参数对象
     * @throws RuntimeException 当结果类型无法转换时抛出
     */
    @Override
    public Parameter<?> getValue() {
        if (this.result instanceof Boolean) {
            return Parameter.Type.BOOL.newParameter(this.result);
        }
        if (this.result instanceof String) {
            return Parameter.Type.STRING.newParameter(this.result);
        }
        if (this.result instanceof Number) {
            return Parameter.Type.NUMBER.newParameter(this.result);
        }
        throw new RuntimeException("表达式计算结果类型: " + this.result.getClass() + "无法转换");
    }
}
