package dev.jianmu.el;

import dev.jianmu.el.antlr4.JianMuElBaseVisitor;
import dev.jianmu.el.antlr4.JianMuElParser;
import dev.jianmu.workflow.el.EvaluationContext;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 语法树遍历实现类，属于 el 模块。
 * <p>
 * 继承自 ANTLR4 自动生成的 {@link JianMuElBaseVisitor}，实现了对建木表达式语法分析树的遍历与求值。
 * 核心功能包括：字面量解析、表达式运算（算术运算、布尔逻辑、字符串操作、null运算、类型转换）、
 * 变量引用解析、模板字符串解析，以及对象属性访问和方法调用的反射支持。
 * </p>
 *
 * @author Ethan Liu
 */
public class ElVisitorImpl extends JianMuElBaseVisitor {
    /** 求值上下文，用于解析表达式中的变量引用 */
    private final EvaluationContext context;

    /**
     * 构造语法树遍历器，传入求值上下文用于变量解析。
     *
     * @param context 求值上下文，提供变量名与变量值的映射
     */
    public ElVisitorImpl(EvaluationContext context) {
        this.context = context;
    }

    /**
     * 访问等式节点，将求值委托给子表达式节点。
     *
     * @param ctx 等式语法树上下文
     * @return 表达式求值结果
     */
    @Override
    public Object visitEquation(JianMuElParser.EquationContext ctx) {
        return visit(ctx.expression());
    }

    /**
     * 访问字面量节点，解析布尔值、浮点数、字符串、整数和null字面量。
     *
     * @param ctx 字面量语法树上下文
     * @return 解析后的字面量值
     * @throws RuntimeException 当字面量类型无法识别时抛出
     */
    @Override
    public Object visitLiteral(JianMuElParser.LiteralContext ctx) {
        if (null != ctx.BOOL_LITERAL()) {
            return Boolean.valueOf(ctx.BOOL_LITERAL().getText());
        }
        if (null != ctx.FLOAT_LITERAL()) {
            return new BigDecimal(ctx.FLOAT_LITERAL().getText());
        }
        // 去掉首尾双引号
        if (null != ctx.STRING_LITERAL()) {
            String s = ctx.STRING_LITERAL().getText();
            s = s.substring(1);
            s = s.substring(0, s.length() - 1);
            return s;
        }
        if (null != ctx.INT_LITERAL()) {
            return new BigDecimal(ctx.INT_LITERAL().getText());
        }
        if (null != ctx.NULL_LITERAL()) {
            return null;
        }
        throw new RuntimeException("字面量解析错误: " + ctx.getText());
    }

    /**
     * 访问表达式节点，根据操作符类型执行相应的运算。
     * <p>
     * 支持的运算类型包括：前缀非运算、null值比较运算、数字算术与比较运算、
     * 布尔逻辑运算、字符串运算，以及不同类型间的隐式类型转换。
     * </p>
     *
     * @param ctx 表达式语法树上下文
     * @return 表达式运算结果
     */
    @Override
    public Object visitExpression(JianMuElParser.ExpressionContext ctx) {
        // 最小词法单元解析
        if (ctx.expression().size() == 0) {
            return visit(ctx.primary());
        }
        //
        if (ctx.prefix != null) {
            Object value = visit(ctx.expression(0));
            return this.notOperation(value, ctx.prefix.getType(), ctx.prefix.getText());
        }
        // 表达式关系等式运算
        Object left = visit(ctx.expression(0));
        Object right = visit(ctx.expression(1));
        // null 运算
        if (null == left || null == right) {
            return this.nullOperation(left, right, ctx.bop.getType(), ctx.bop.getText());
        }
        // 数字运算
        if (left instanceof BigDecimal && right instanceof BigDecimal) {
            return this.arithmetic((BigDecimal) left, (BigDecimal) right, ctx.bop.getType(), ctx.bop.getText());
        }
        // 布尔运算
        if (left instanceof Boolean && right instanceof Boolean) {
            return this.logic((Boolean) right, (Boolean) left, ctx.bop.getType(), ctx.bop.getText());
        }
        // 字符串运算
        if (left instanceof String && right instanceof String) {
            return this.string((String) right, (String) left, ctx.bop.getType(), ctx.bop.getText());
        }
        return this.typeCasting(right, left, ctx.bop.getType(), ctx.getText());
    }

    /**
     * 访问主要表达式节点，解析字面量、括号表达式、变量引用和模板字符串。
     *
     * @param ctx 主要表达式语法树上下文
     * @return 解析后的值
     * @throws RuntimeException 当主要表达式类型无法识别时抛出
     */
    @Override
    public Object visitPrimary(JianMuElParser.PrimaryContext ctx) {
        if (null != ctx.literal()) {
            return visit(ctx.literal());
        }
        if (null != ctx.expression()) {
            return visit(ctx.expression());
        }
        if (null != ctx.VARNAME()) {
            // 去掉头尾的$和{}
            var variableName = ctx.VARNAME().getText();
            variableName = variableName.substring(2);
            variableName = variableName.substring(0, variableName.length() - 1);
            return this.context.getVariable(variableName);
        }
        if (null != ctx.TEMPLATE()) {
            return this.template(ctx.TEMPLATE().getText());
        }
        throw new RuntimeException("Primary解析错误: " + ctx.getText());
    }

    /**
     * 执行前缀非运算，对布尔值取反。
     *
     * @param value 操作数值
     * @param flag  操作符的类型标记
     * @param op   操作符的文本表示
     * @return 取反后的布尔值
     * @throws RuntimeException 当操作数不是布尔值或不支持该操作符时抛出
     */
    private Boolean notOperation(Object value, int flag, String op) {
        if (!(value instanceof Boolean)) {
            throw new RuntimeException("非Boolean值不支持该操作符" + op);
        }
        if (flag == JianMuElParser.NOT) {
            var o = (Boolean) value;
            return !o;
        }
        throw new RuntimeException("Boolean值不支持该操作符" + op);
    }

    /**
     * 执行涉及null值的比较运算，仅支持相等（==）和不等（!=）判断。
     *
     * @param left  左操作数
     * @param right 右操作数
     * @param flag  操作符的类型标记
     * @param op   操作符的文本表示
     * @return 比较结果的布尔值
     * @throws RuntimeException 当null值不支持该操作符时抛出
     */
    private Boolean nullOperation(Object left, Object right, int flag, String op) {
        if (flag == JianMuElParser.EQ) {
            return left == right;
        }
        if (flag == JianMuElParser.NE) {
            return left != right;
        }
        throw new RuntimeException("null不支持使用该操作符" + op);
    }

    /**
     * 通过反射获取对象的指定字段值，并将数值类型统一转换为BigDecimal。
     * <p>
     * 支持的类型转换：Integer、Long、Float、Double 转为 BigDecimal。
     * 不支持 Byte、Short、Character 类型的字段获取。
     * </p>
     *
     * @param left      目标对象
     * @param filedName 字段名
     * @return 字段值，数值类型已转换为BigDecimal
     * @throws RuntimeException 当字段类型为Byte、Short或Character时抛出
     */
    private Object fieldValue(Object left, String filedName) {
        Object value = ReflectUntil.getFieldValue(left, filedName);
        if (value instanceof Integer) {
            return BigDecimal.valueOf((Integer) value);
        }
        if (value instanceof Long) {
            return BigDecimal.valueOf((Long) value);
        }
        if (value instanceof Float) {
            String v = Float.toString((Float) value);
            return new BigDecimal(v);
        }
        if (value instanceof Double) {
            String v = Double.toString((Double) value);
            return new BigDecimal(v);
        }
        if (value instanceof Byte) {
            throw new RuntimeException("不支持获取Byte类型的属性");
        }
        if (value instanceof Short) {
            throw new RuntimeException("不支持获取Short类型的属性");
        }
        if (value instanceof Character) {
            throw new RuntimeException("不支持获取Character类型的属性");
        }
        return ReflectUntil.getFieldValue(left, filedName);
    }

    /**
     * 通过反射调用对象的指定方法。
     *
     * @param left       目标对象
     * @param right      方法参数列表
     * @param methodName 方法名
     * @return 方法调用的返回值
     */
    private Object methodCall(Object left, Object right, String methodName) {
        List<Object> args = (List) right;
        return ReflectUntil.invokeMethod(left, methodName, args);
    }

    /**
     * 执行字符串运算，支持相等比较（==）、不等比较（!=）和字符串拼接（+）。
     *
     * @param left  右操作数字符串
     * @param right 左操作数字符串
     * @param flag  操作符的类型标记
     * @param op   操作符的文本表示
     * @return 运算结果，比较运算返回布尔值，拼接运算返回新字符串
     * @throws RuntimeException 当字符串不支持该操作符时抛出
     */
    private Object string(String left, String right, int flag, String op) {
        if (flag == JianMuElParser.EQ) {
            return left.equals(right);
        }
        if (flag == JianMuElParser.NE) {
            return !left.equals(right);
        }
        if (flag == JianMuElParser.PLUS) {
            return right + left;
        }
        throw new RuntimeException("字符串不支持使用该操作符: " + op);
    }

    /**
     * 执行布尔逻辑运算，支持相等比较（==）、不等比较（!=）、逻辑与（&&）和逻辑或（||）。
     *
     * @param left  右操作数布尔值
     * @param right 左操作数布尔值
     * @param flag  操作符的类型标记
     * @param op   操作符的文本表示
     * @return 逻辑运算结果的布尔值
     * @throws RuntimeException 当布尔值不支持该操作符时抛出
     */
    private Boolean logic(Boolean left, Boolean right, int flag, String op) {
        if (flag == JianMuElParser.EQ) {
            return left == right;
        }
        if (flag == JianMuElParser.NE) {
            return left != right;
        }
        if (flag == JianMuElParser.AND) {
            return left && right;
        }
        if (flag == JianMuElParser.OR) {
            return left || right;
        }
        throw new RuntimeException("布尔值不支持使用该操作符" + op);
    }

    /**
     * 执行数字算术与比较运算。
     * <p>
     * 支持的算术运算：乘法（*）、除法（/，保留2位小数四舍五入）、取模（%）、加法（+）、减法（-）。
     * 支持的比较运算：等于（==）、不等于（!=）、大于（>）、大于等于（>=）、小于（<）、小于等于（<=）。
     * </p>
     *
     * @param left  左操作数
     * @param right 右操作数
     * @param flag  操作符的类型标记
     * @param op   操作符的文本表示
     * @return 算术运算返回BigDecimal，比较运算返回Boolean
     * @throws RuntimeException 当数字不支持该操作符时抛出
     */
    private Object arithmetic(BigDecimal left, BigDecimal right, int flag, String op) {
        if (flag == JianMuElParser.TIMES) {
            return left.multiply(right);
        }
        if (flag == JianMuElParser.DIV) {
            return left.divide(right, 2, RoundingMode.HALF_UP);
        }
        if (flag == JianMuElParser.MODULO) {
            return left.divideAndRemainder(right)[1];
        }
        if (flag == JianMuElParser.PLUS) {
            return left.add(right);
        }
        if (flag == JianMuElParser.MINUS) {
            return left.subtract(right);
        }

        if (flag == JianMuElParser.EQ) {
            return left.compareTo(right) == 0;
        }
        if (flag == JianMuElParser.NE) {
            return left.compareTo(right) != 0;
        }
        if (flag == JianMuElParser.GT) {
            return left.compareTo(right) > 0;
        }
        if (flag == JianMuElParser.GE) {
            return left.compareTo(right) > -1;
        }
        if (flag == JianMuElParser.LT) {
            return left.compareTo(right) < 0;
        }
        if (flag == JianMuElParser.LE) {
            return left.compareTo(right) < 1;
        }
        throw new RuntimeException("数字不支持使用该操作符" + op);
    }

    /**
     * 执行隐式类型转换运算，当左右操作数类型不同时，仅支持加号（+）运算，
     * 将两个操作数转为字符串后进行拼接。
     *
     * @param left 右操作数
     * @param right 左操作数
     * @param flag  操作符的类型标记
     * @param exp  原始表达式文本
     * @return 字符串拼接结果
     * @throws RuntimeException 当操作符不是加号时抛出
     */
    private Object typeCasting(Object left, Object right, int flag, String exp) {
        if (!(flag == JianMuElParser.PLUS)) {
            throw new RuntimeException("不支持此类运算: " + exp);
        }
        return right.toString() + left.toString();
    }

    /**
     * 解析模板字符串，去掉首尾的反引号标记后，使用占位符解析器替换其中的变量引用。
     *
     * @param template 模板字符串，包含反引号包裹和 ${...} 占位符
     * @return 替换占位符后的字符串
     */
    private String template(String template) {
        template = template.substring(1);
        template = template.substring(0, template.length() - 1);
        var resolver = PlaceholderResolver.getDefaultResolver();
        return resolver.resolveByContext(template, this.context);
    }
}
