package dev.jianmu.workflow.el;

import java.util.Optional;

/**
 * 表达式接口，属于 workflow-core 模块表达式语言层。
 * <p>
 * 表示一个已解析的表达式对象，由 {@link ExpressionLanguage#parseExpression(String)} 解析生成。
 * 定义表达式的通用契约，包括获取表达式文本、变量名、有效性判断等功能。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public interface Expression {
    /**
     * 获取表达式字符串。
     *
     * @return 表达式字符串
     */
    String getExpression();

    /**
     * 获取表达式中的变量名。
     *
     * @return 变量名的Optional，若表达式不包含变量则返回空Optional
     */
    Optional<String> getVariableName();

    /**
     * 判断表达式是否为静态表达式（不包含变量）。
     *
     * @return 是否为静态表达式
     */
    boolean isStatic();

    /**
     * 判断表达式是否有效。
     *
     * @return 表达式是否有效
     */
    boolean isValid();

    /**
     * 获取表达式验证失败时的错误信息。
     *
     * @return 失败信息，若表达式有效则返回null
     */
    String getFailureMessage();
}
