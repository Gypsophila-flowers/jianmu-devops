// Generated from JianMuEl.g4 by ANTLR 4.9.1

package dev.jianmu.el.antlr4;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * 建木表达式语言语法树监听器接口，由 ANTLR 4.9.1 从 JianMuEl.g4 语法文件自动生成。
 * <p>
 * 属于 el 模块的 antlr4 子包，定义了遍历 {@link JianMuElParser} 生成的语法分析树时
 * 的进入和退出回调方法，包括等式、字面量、表达式和主要表达式四种语法节点。
 * </p>
 */
public interface JianMuElListener extends ParseTreeListener {
	/**
	 * 进入方程式规则节点时的回调方法。
	 * @param ctx 方程式语法树上下文
	 */
	void enterEquation(JianMuElParser.EquationContext ctx);
	/**
	 * 离开方程式规则节点时的回调方法。
	 * @param ctx 方程式语法树上下文
	 */
	void exitEquation(JianMuElParser.EquationContext ctx);
	/**
	 * 进入字面量规则节点时的回调方法。
	 * @param ctx 字面量语法树上下文
	 */
	void enterLiteral(JianMuElParser.LiteralContext ctx);
	/**
	 * 离开字面量规则节点时的回调方法。
	 * @param ctx 字面量语法树上下文
	 */
	void exitLiteral(JianMuElParser.LiteralContext ctx);
	/**
	 * 进入表达式规则节点时的回调方法。
	 * @param ctx 表达式语法树上下文
	 */
	void enterExpression(JianMuElParser.ExpressionContext ctx);
	/**
	 * 离开表达式规则节点时的回调方法。
	 * @param ctx 表达式语法树上下文
	 */
	void exitExpression(JianMuElParser.ExpressionContext ctx);
	/**
	 * 进入 primary 规则节点时的回调方法。
	 * @param ctx primary 语法树上下文
	 */
	void enterPrimary(JianMuElParser.PrimaryContext ctx);
	/**
	 * 离开 primary 规则节点时的回调方法。
	 * @param ctx primary 语法树上下文
	 */
	void exitPrimary(JianMuElParser.PrimaryContext ctx);
}