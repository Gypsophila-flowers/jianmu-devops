package dev.jianmu.el;

import dev.jianmu.workflow.aggregate.parameter.Parameter;
import dev.jianmu.workflow.el.EvaluationContext;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 表达式求值上下文实现类，属于 el 模块。
 * <p>
 * 实现了 {@link EvaluationContext} 接口，为表达式引擎提供变量名与变量值的映射关系。
 * 核心功能包括：向上下文中添加不同类型的变量（BigDecimal、String、Boolean、Integer、Long、Float、Double 及其数组类型、Parameter 类型），
 * 以及根据变量名获取变量值。数值类型的变量在添加时会统一转换为 BigDecimal 类型。
 * </p>
 *
 * @author Ethan Liu
 */
public class ElContext implements EvaluationContext {

    /** 变量名与变量值的映射表，存储所有添加到上下文中的变量 */
    private Map<String, Object> map = new HashMap<>();

    /**
     * 添加 BigDecimal 类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, BigDecimal value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 BigDecimal 数组类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值数组
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, BigDecimal[] value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 String 类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, String value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 String 数组类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值数组
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, String[] value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 Boolean 类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Boolean value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 Boolean 数组类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值数组
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Boolean[] value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 Integer 类型的变量到上下文中，内部会转换为 BigDecimal 存储。
     *
     * @param name  变量名
     * @param value 变量值
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Integer value) {
        this.map.put(name, BigDecimal.valueOf(value));
        return this;
    }

    /**
     * 添加 Integer 数组类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值数组
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Integer[] value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 Long 类型的变量到上下文中，内部会转换为 BigDecimal 存储。
     *
     * @param name  变量名
     * @param value 变量值
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Long value) {
        this.map.put(name, BigDecimal.valueOf(value));
        return this;
    }

    /**
     * 添加 Long 数组类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值数组
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Long[] value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 Float 类型的变量到上下文中，内部会转换为 BigDecimal 存储。
     *
     * @param name  变量名
     * @param value 变量值
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Float value) {
        this.map.put(name, new BigDecimal(value.toString()));
        return this;
    }

    /**
     * 添加 Float 数组类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值数组
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Float[] value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 Double 类型的变量到上下文中，内部会转换为 BigDecimal 存储。
     *
     * @param name  变量名
     * @param value 变量值
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Double value) {
        this.map.put(name, new BigDecimal(value.toString()));
        return this;
    }

    /**
     * 添加 Double 数组类型的变量到上下文中。
     *
     * @param name  变量名
     * @param value 变量值数组
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Double[] value) {
        this.map.put(name, value);
        return this;
    }

    /**
     * 添加 Parameter 类型的变量到上下文中，内部会提取参数的实际值存储。
     *
     * @param name  变量名
     * @param value 参数对象
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String name, Parameter value) {
        this.map.put(name, value.getValue());
        return this;
    }

    /**
     * 添加带作用域的 Parameter 类型变量到上下文中，变量名格式为 "scope.name"。
     *
     * @param scope 作用域标识
     * @param name  变量名
     * @param value 参数对象
     * @return 当前求值上下文，支持链式调用
     */
    public EvaluationContext add(String scope, String name, Parameter value) {
        this.map.put(scope + "." + name, value.getValue());
        return this;
    }

    /**
     * 根据变量名获取变量值。若变量不存在，则返回字符串 "null"。
     *
     * @param variableName 变量名
     * @return 变量值，若不存在则返回 "null"
     */
    @Override
    public Object getVariable(String variableName) {
        var value = this.map.get(variableName);
        return Objects.requireNonNullElse(value, "null");
    }
}
