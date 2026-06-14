package dev.jianmu.el;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 字符串运算测试类。
 * <p>
 * 验证建木EL引擎对字符串类型运算的支持，包括：
 * <ul>
 *   <li>相等比较（==）：两个字符串内容相同</li>
 *   <li>不等比较（!=）：字符串内容不同（大小写、空格差异）</li>
 *   <li>字符串拼接（+）：两个字符串首尾连接</li>
 * </ul>
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-09-01 12:38
 */
@DisplayName("字符串运算测试")
public class StringTest {

    @Test
    @DisplayName("相等测试")
    public void eqTest() {
        String ep = "\"abc\" == \"abc\"";
        Object result = El.eval(ep);
        assertEquals(result, true);
    }

    @Test
    @DisplayName("不等测试")
    public void neqTest1() {
        String ep = "\"abc\" != \"ABC\"";
        Object result = El.eval(ep);
        assertEquals(result, true);
    }

    @Test
    @DisplayName("不等测试")
    public void neqTest2() {
        String ep = "\"abc\" != \"abc \"";
        Object result = El.eval(ep);
        assertEquals(result, true);
    }

    @Test
    @DisplayName("相加测试")
    public void plusTest() {
        String ep = "\"abc\" + \"123\"";
        Object result = El.eval(ep);
        assertEquals(result, "abc123");
    }
}
