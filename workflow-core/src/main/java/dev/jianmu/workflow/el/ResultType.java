package dev.jianmu.workflow.el;

/**
 * 表达式计算结果类型枚举，属于 workflow-core 模块表达式语言层。
 * <p>
 * 定义表达式计算结果可能的数据类型，包括布尔型、字符串型、数值型、
 * 密钥型、未知型和无效型。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-01-21
 */
public enum ResultType {
    /** 布尔型 */
    BOOLEAN,
    /** 字符串型 */
    STRING,
//    /** 数值型 */
//    NUMBER,
//    /** 密钥型 */
//    SECRET,
//    /** 未知型 */
//    UNKNOWN,
//    /** 无效型 */
//    INVALID
}
