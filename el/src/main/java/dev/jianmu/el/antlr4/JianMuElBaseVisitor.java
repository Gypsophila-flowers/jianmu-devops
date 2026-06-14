// Generated from JianMuEl.g4 by ANTLR 4.9.1

package dev.jianmu.el.antlr4;

import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;

/**
 * 建木表达式语言语法树访问器空实现类，由 ANTLR 4.9.1 从 JianMuEl.g4 语法文件自动生成。
 * <p>
 * 属于 el 模块的 antlr4 子包，提供了 {@link JianMuElVisitor} 的默认实现，
 * 每个访问方法默认委托给 {@link #visitChildren}，可被子类继承以仅覆盖感兴趣的访问方法。
 * </p>
 *
 * @param <T> 访问操作的返回类型，无返回值时使用 {@link Void}
 */
public class JianMuElBaseVisitor<T> extends AbstractParseTreeVisitor<T> implements JianMuElVisitor<T> {
	/**
	 * 访问方程式规则节点，默认委托给 {@link #visitChildren} 处理子节点。
	 * @param ctx 方程式语法树上下文
	 * @return 子节点的访问结果
	 */
	@Override public T visitEquation(JianMuElParser.EquationContext ctx) { return visitChildren(ctx); }
	/**
	 * 访问字面量规则节点，默认委托给 {@link #visitChildren} 处理子节点。
	 * @param ctx 字面量语法树上下文
	 * @return 子节点的访问结果
	 */
	@Override public T visitLiteral(JianMuElParser.LiteralContext ctx) { return visitChildren(ctx); }
	/**
	 * 访问表达式规则节点，默认委托给 {@link #visitChildren} 处理子节点。
	 * @param ctx 表达式语法树上下文
	 * @return 子节点的访问结果
	 */
	@Override public T visitExpression(JianMuElParser.ExpressionContext ctx) { return visitChildren(ctx); }
	/**
	 * 访问 primary 规则节点，默认委托给 {@link #visitChildren} 处理子节点。
	 * @param ctx primary 语法树上下文
	 * @return 子节点的访问结果
	 */
	@Override public T visitPrimary(JianMuElParser.PrimaryContext ctx) { return visitChildren(ctx); }
}