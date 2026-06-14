// Generated from JianMuEl.g4 by ANTLR 4.9.1

package dev.jianmu.el.antlr4;

import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * 建木表达式语言语法树访问器接口，由 ANTLR 4.9.1 从 JianMuEl.g4 语法文件自动生成。
 * <p>
 * 属于 el 模块的 antlr4 子包，定义了访问 {@link JianMuElParser} 生成的语法分析树时
 * 的访问方法，包括等式、字面量、表达式和主要表达式四种语法节点。
 * </p>
 *
 * @param <T> 访问操作的返回类型，无返回值时使用 {@link Void}
 */
public interface JianMuElVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * 访问方程式规则节点。
	 * @param ctx 方程式语法树上下文
	 * @return 访问操作的结果
	 */
	T visitEquation(JianMuElParser.EquationContext ctx);
	/**
	 * 访问字面量规则节点。
	 * @param ctx 字面量语法树上下文
	 * @return 访问操作的结果
	 */
	T visitLiteral(JianMuElParser.LiteralContext ctx);
	/**
	 * 访问表达式规则节点。
	 * @param ctx 表达式语法树上下文
	 * @return 访问操作的结果
	 */
	T visitExpression(JianMuElParser.ExpressionContext ctx);
	/**
	 * 访问 primary 规则节点。
	 * @param ctx primary 语法树上下文
	 * @return 访问操作的结果
	 */
	T visitPrimary(JianMuElParser.PrimaryContext ctx);
}