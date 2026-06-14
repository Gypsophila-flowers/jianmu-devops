package dev.jianmu.el;

import dev.jianmu.el.antlr4.JianMuElLexer;
import dev.jianmu.el.antlr4.JianMuElParser;
import dev.jianmu.el.antlr4.JianMuElVisitor;
import dev.jianmu.workflow.el.EvaluationContext;
import dev.jianmu.workflow.el.Expression;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.Optional;

/**
 * 表达式引擎入口类，属于 el 模块。
 * <p>
 * 基于ANTLR4实现对建木表达式语言（JianMu EL）的解析与求值。
 * 核心功能包括：表达式的词法分析、语法分析、预编译以及求值计算。
 * 支持数字运算、布尔逻辑、字符串操作、变量引用和模板解析等表达式类型。
 * </p>
 *
 * @author Ethan Liu
 */
public class El implements Expression {
    /** 求值上下文，提供变量名与变量值的映射 */
    private EvaluationContext context;
    /** 语法分析树，由ANTLR4解析表达式后生成 */
    private ParseTree tree;
    /** 原始表达式字符串 */
    private String expr;
    /** 表达式是否有效，成功通过词法分析和语法分析后为true */
    private boolean valid;

    /**
     * 构造表达式对象，对输入的表达式字符串进行词法分析和语法分析，生成语法分析树。
     *
     * @param expr 表达式字符串
     */
    public El(String expr) {
        // 对每一个输入的字符串，构造一个 CharStream 流 input
        CharStream input = CharStreams.fromString(expr);
        // 用 input 构造词法分析器 lexer，词法分析的作用是将字符聚集成单词或者符号
        JianMuElLexer lexer = new JianMuElLexer(input);
        // 用词法分析器 lexer 构造一个记号流 tokens
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        // 再使用 tokens 构造语法分析器 parser,至此已经完成词法分析和语法分析的准备工作
        JianMuElParser parser = new JianMuElParser(tokens);
        // 最终调用语法分析器的规则 r（这个是我们在Interpreter.g4里面定义的那个规则），完成对表达式的验证
        this.tree = parser.equation();
        this.expr = expr;
        this.valid = true;
    }

    /**
     * 在给定的求值上下文中对预编译的表达式进行求值。
     *
     * @param context 求值上下文，提供变量名与变量值的映射
     * @return 表达式求值结果
     * @throws RuntimeException 当不存在预编译的表达式时抛出
     */
    public Object eval(EvaluationContext context) {
        if (null != this.tree) {
            this.context = context;
            return this.calculate();
        }
        throw new RuntimeException("不存在预编译的表达式");
    }

    /**
     * 私有构造方法，同时传入求值上下文和表达式字符串，用于静态求值方法内部使用。
     *
     * @param context 求值上下文，提供变量名与变量值的映射
     * @param expr    表达式字符串
     */
    private El(EvaluationContext context, String expr) {
        this.context = context;
        // 对每一个输入的字符串，构造一个 CharStream 流 input
        CharStream input = CharStreams.fromString(expr);
        // 用 input 构造词法分析器 lexer，词法分析的作用是将字符聚集成单词或者符号
        JianMuElLexer lexer = new JianMuElLexer(input);
        // 用词法分析器 lexer 构造一个记号流 tokens
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        // 再使用 tokens 构造语法分析器 parser,至此已经完成词法分析和语法分析的准备工作
        JianMuElParser parser = new JianMuElParser(tokens);
        // 最终调用语法分析器的规则 r（这个是我们在Interpreter.g4里面定义的那个规则），完成对表达式的验证
        this.tree = parser.equation();
        this.expr = expr;
        this.valid = true;
    }

    /**
     * 使用访问器模式遍历语法分析树，执行表达式求值计算。
     *
     * @return 表达式求值结果
     */
    private Object calculate() {
        JianMuElVisitor jianMuElVisitor = new ElVisitorImpl(this.context);
        // 开始遍历语法分析树, 并返回结果
        return jianMuElVisitor.visit(tree);
    }

    /**
     * 静态方法：直接对表达式字符串进行求值，无需提供求值上下文。
     *
     * @param expr 表达式字符串
     * @return 表达式求值结果
     */
    public static Object eval(String expr) {
        return new El(expr).calculate();
    }

    /**
     * 静态方法：在给定的求值上下文中对表达式字符串进行求值。
     *
     * @param context 求值上下文，提供变量名与变量值的映射
     * @param expr    表达式字符串
     * @return 表达式求值结果
     */
    public static Object eval(EvaluationContext context, String expr) {
        return new El(context, expr).calculate();
    }

    /**
     * 获取原始表达式字符串。
     *
     * @return 表达式字符串
     */
    @Override
    public String getExpression() {
        return this.expr;
    }

    /**
     * 获取表达式中的变量名。当前实现始终返回空的Optional。
     *
     * @return 变量名的Optional，当前始终为空
     */
    @Override
    public Optional<String> getVariableName() {
        return Optional.empty();
    }

    /**
     * 判断表达式是否为静态表达式（不包含变量）。当前实现始终返回false。
     *
     * @return 是否为静态表达式，当前始终返回false
     */
    @Override
    public boolean isStatic() {
        return false;
    }

    /**
     * 判断表达式是否有效。当表达式成功通过词法分析和语法分析后即为有效。
     *
     * @return 表达式是否有效
     */
    @Override
    public boolean isValid() {
        return this.valid;
    }

    /**
     * 获取表达式验证失败时的错误信息。当前实现始终返回null。
     *
     * @return 失败信息，当前始终返回null
     */
    @Override
    public String getFailureMessage() {
        return null;
    }
}
