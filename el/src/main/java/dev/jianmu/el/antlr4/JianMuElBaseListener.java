// Generated from JianMuEl.g4 by ANTLR 4.9.1

package dev.jianmu.el.antlr4;


import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.TerminalNode;

/**
 * 建木表达式语言语法树监听器空实现类，由 ANTLR 4.9.1 从 JianMuEl.g4 语法文件自动生成。
 * <p>
 * 属于 el 模块的 antlr4 子包，提供了 {@link JianMuElListener} 的空实现，
 * 可被子类继承以仅处理感兴趣的语法节点回调。
 * </p>
 */
public class JianMuElBaseListener implements JianMuElListener {
	/**
	 * 进入方程式规则节点时的回调。
	 * <p>默认实现为空操作，子类可覆盖以处理方程式节点的进入事件。</p>
	 */
	@Override public void enterEquation(JianMuElParser.EquationContext ctx) { }
	/**
	 * 离开方程式规则节点时的回调。
	 * <p>默认实现为空操作，子类可覆盖以处理方程式节点的离开事件。</p>
	 */
	@Override public void exitEquation(JianMuElParser.EquationContext ctx) { }
	/**
	 * 进入字面量规则节点时的回调。
	 * <p>字面量包括布尔值、整型、浮点型、字符串等基本数据类型常量。
	 * 默认实现为空操作，子类可覆盖以处理字面量节点的进入事件。</p>
	 */
	@Override public void enterLiteral(JianMuElParser.LiteralContext ctx) { }
	/**
	 * 离开字面量规则节点时的回调。
	 * <p>默认实现为空操作，子类可覆盖以处理字面量节点的离开事件。</p>
	 */
	@Override public void exitLiteral(JianMuElParser.LiteralContext ctx) { }
	/**
	 * 进入表达式规则节点时的回调。
	 * <p>表达式是建木EL的核心语法结构，涵盖算术运算、关系比较、逻辑运算、
	 * 字符串拼接及三元条件运算等。默认实现为空操作，子类可覆盖以处理表达式节点的进入事件。</p>
	 */
	@Override public void enterExpression(JianMuElParser.ExpressionContext ctx) { }
	/**
	 * 离开表达式规则节点时的回调。
	 * <p>默认实现为空操作，子类可覆盖以处理表达式节点的离开事件。</p>
	 */
	@Override public void exitExpression(JianMuElParser.ExpressionContext ctx) { }
	/**
	 * 进入 primary 规则节点时的回调。
	 * <p>Primary 是表达式的最基本单元，包括字面量、变量引用和括号分组子表达式。
	 * 默认实现为空操作，子类可覆盖以处理 primary 节点的进入事件。</p>
	 */
	@Override public void enterPrimary(JianMuElParser.PrimaryContext ctx) { }
	/**
	 * 离开 primary 规则节点时的回调。
	 * <p>默认实现为空操作，子类可覆盖以处理 primary 节点的离开事件。</p>
	 */
	@Override public void exitPrimary(JianMuElParser.PrimaryContext ctx) { }

	/**
	 * 进入任意规则节点时的通用回调。
	 * <p>在遍历语法树时，每进入一个规则节点都会触发此方法。
	 * 默认实现为空操作，子类可覆盖以实现对所有规则节点的统一前置处理。</p>
	 */
	@Override public void enterEveryRule(ParserRuleContext ctx) { }
	/**
	 * 离开任意规则节点时的通用回调。
	 * <p>在遍历语法树时，每离开一个规则节点都会触发此方法。
	 * 默认实现为空操作，子类可覆盖以实现对所有规则节点的统一后置处理。</p>
	 */
	@Override public void exitEveryRule(ParserRuleContext ctx) { }
	/**
	 * 访问终结符节点（词法单元）时的回调。
	 * <p>终结符是语法树中的叶子节点，对应输入中的具体词法符号。
	 * 默认实现为空操作，子类可覆盖以处理终结符的访问事件。</p>
	 */
	@Override public void visitTerminal(TerminalNode node) { }
	/**
	 * 访问错误节点时的回调。
	 * <p>当词法分析或语法分析过程中遇到错误时，会生成错误节点。
	 * 默认实现为空操作，子类可覆盖以实现自定义的错误处理逻辑。</p>
	 */
	@Override public void visitErrorNode(ErrorNode node) { }
}