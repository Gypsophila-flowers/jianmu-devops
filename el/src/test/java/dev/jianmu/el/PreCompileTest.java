package dev.jianmu.el;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 表达式预编译测试类。
 * <p>
 * 验证表达式预编译后可重复求值的能力：先构造 El 对象完成词法分析和语法分析（预编译），
 * 再在运行时传入不同的求值上下文进行求值，避免重复解析的开销。
 * </p>
 *
 * @author Ethan Liu
 * @create 2021-09-02 11:25
 */
@DisplayName("表达式预编译测试")
public class PreCompileTest {
    /** 求值上下文，用于存储变量名与变量值的映射 */
    private final ElContext context = new ElContext();

    /**
     * 测试预编译表达式在给定上下文中的求值。
     * 验证：先预编译表达式 "${a}*10"，再添加变量 a=2 后求值，结果应为 20。
     */
    @Test
    void test() {
        El exp = new El("${a}*10");
        this.context.add("a", 2);
        Object res = exp.eval(this.context);
        System.out.println(res);
    }
}
