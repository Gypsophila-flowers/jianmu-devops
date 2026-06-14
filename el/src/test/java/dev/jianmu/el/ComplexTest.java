package dev.jianmu.el;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 复合运算测试类。
 * <p>
 * 验证建木EL引擎在混合类型表达式中的综合求值能力，
 * 包括字符串拼接、数字算术运算、布尔逻辑运算、变量引用和模板字符串的混合使用。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-09-02 09:11
 */
@DisplayName("复合运算测试")
public class ComplexTest {
    /** 求值上下文，用于存储变量名与变量值的映射 */
    private final ElContext context = new ElContext();

    /**
     * 测试复合表达式的求值：字符串拼接 + 数字乘法 + 模板字符串布尔运算。
     * 验证：${a} +"---" + ${b} * ${d} + "---" + `${a} != ${b} == ${c}` 的结果为 "aaa---96.9---aaa != 32.3 == false"
     */
    @Test()
    @DisplayName("复合运算测试")
    void complexTest() {
        this.context.add("a", "aaa");
        this.context.add("b", new BigDecimal("32.3"));
        this.context.add("c", false);
        this.context.add("d", new BigDecimal("3"));
        String eq = "${a} +\"---\" +  ${b} * ${d} + \"---\" + `${a} != ${b} == ${c}`";
        Object result = El.eval(this.context, eq);
        assertEquals(result, "aaa---96.9---aaa != 32.3 == false");
    }
}
