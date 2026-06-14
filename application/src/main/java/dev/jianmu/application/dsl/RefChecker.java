package dev.jianmu.application.dsl;

import java.util.regex.Pattern;

/**
 * 引用标识校验器
 * <p>
 * 属于application模块dsl包，用于校验节点定义的唯一引用标识是否符合命名规范。
 * 规则：以英文字母开头，且由下划线、数字和英文字母组成的4-30位字符串。
 * </p>
 *
 * @author Ethan Liu
 */
public class RefChecker {
    /** 引用标识正则表达式 */
    public static final String REF_REG = "^[a-zA-Z][a-zA-Z0-9_]{3,29}$";

    /**
     * 校验引用标识是否符合规范
     *
     * @param ref 引用标识字符串
     * @throws IllegalArgumentException 若不符合规范则抛出异常
     */
    public static void check(String ref) {
        var result = Pattern.matches(REF_REG, ref);
        if (!result) {
            throw new IllegalArgumentException("唯一标识以英文字母开头，且由下划线、数字和英文字母组成的4-30位字符串");
        }
    }
}
