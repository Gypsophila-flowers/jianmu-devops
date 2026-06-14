package dev.jianmu.el;

import dev.jianmu.workflow.el.EvaluationContext;

import java.util.function.Function;

/**
 * 占位符解析器，属于 el 模块。
 * <p>
 * 用于解析字符串中以 "${" 和 "}" 包裹的占位符，并将其替换为对应的变量值。
 * 核心功能包括：基于自定义规则的占位符替换、基于求值上下文的占位符替换，
 * 以及支持自定义占位符前缀和后缀。默认占位符格式为 ${...}。
 * </p>
 *
 * @author Ethan Liu
 */
public class PlaceholderResolver {
    /**
     * 默认前缀占位符
     */
    public static final String DEFAULT_PLACEHOLDER_PREFIX = "${";

    /**
     * 默认后缀占位符
     */
    public static final String DEFAULT_PLACEHOLDER_SUFFIX = "}";

    /**
     * 默认单例解析器
     */
    private static PlaceholderResolver defaultResolver = new PlaceholderResolver();

    /**
     * 占位符前缀
     */
    private String placeholderPrefix = DEFAULT_PLACEHOLDER_PREFIX;

    /**
     * 占位符后缀
     */
    private String placeholderSuffix = DEFAULT_PLACEHOLDER_SUFFIX;

    /**
     * 私有无参构造方法，使用默认的占位符前缀和后缀创建解析器。
     */
    private PlaceholderResolver() {
    }

    /**
     * 私有构造方法，使用指定的占位符前缀和后缀创建解析器。
     *
     * @param placeholderPrefix 占位符前缀
     * @param placeholderSuffix 占位符后缀
     */
    private PlaceholderResolver(String placeholderPrefix, String placeholderSuffix) {
        this.placeholderPrefix = placeholderPrefix;
        this.placeholderSuffix = placeholderSuffix;
    }

    /**
     * 获取默认的占位符解析器，即占位符前缀为"${", 后缀为"}"
     *
     * @return 默认的占位符解析器实例
     */
    public static PlaceholderResolver getDefaultResolver() {
        return defaultResolver;
    }

    /**
     * 获取指定前缀和后缀的占位符解析器。
     *
     * @param placeholderPrefix 占位符前缀
     * @param placeholderSuffix 占位符后缀
     * @return 新的占位符解析器实例
     */
    public static PlaceholderResolver getResolver(String placeholderPrefix, String placeholderSuffix) {
        return new PlaceholderResolver(placeholderPrefix, placeholderSuffix);
    }

    /**
     * 根据替换规则来替换指定模板中的占位符值
     *
     * @param content 要解析的字符串
     * @param rule    解析规则回调函数，接收占位符名称并返回替换内容
     * @return 替换占位符后的字符串
     */
    public String resolveByRule(String content, Function<String, String> rule) {
        int start = content.indexOf(this.placeholderPrefix);
        if (start == -1) {
            return content;
        }
        StringBuilder result = new StringBuilder(content);
        while (start != -1) {
            int end = result.indexOf(this.placeholderSuffix, start);
            //获取占位符属性值，如${id}, 即获取id
            String placeholder = result.substring(start + this.placeholderPrefix.length(), end);
            //替换整个占位符内容，即将${id}值替换为替换规则回调中的内容
            String replaceContent = placeholder.trim().isEmpty() ? "" : rule.apply(placeholder);
            result.replace(start, end + this.placeholderSuffix.length(), replaceContent);
            start = result.indexOf(this.placeholderPrefix, start + replaceContent.length());
        }
        return result.toString();
    }

    /**
     * 替换模板中占位符内容，占位符的内容即为EvaluationContext的变量名对应的值，key为占位符中的内容。<br/><br/>
     * 如：content = product:${id}:detail:${did}<br/>
     * valueMap = id -> 1; pid -> 2<br/>
     * 经过解析返回 product:1:detail:2<br/>
     *
     * @param content 模板内容。
     * @param context 值映射
     * @return 替换完成后的字符串。
     */
    public String resolveByContext(String content, final EvaluationContext context) {
        return resolveByRule(content, placeholderValue -> String.valueOf(context.getVariable(placeholderValue)));
    }
}
