package dev.jianmu.workflow.aggregate.parameter;

/**
 * 字符串参数，属于 workflow-core 模块参数聚合。
 * <p>
 * 表示字符串类型的参数值，继承自 {@link Parameter}。
 * 字符串参数的最大长度为65535字节（UTF-8编码）。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-04-20
 */
public class StringParameter extends Parameter<String> {
    /**
     * 创建字符串参数实例。
     *
     * @param value 字符串值
     */
    public StringParameter(String value) {
        super(value);
        this.type = Type.STRING;
    }

    /**
     * 创建字符串参数实例（带是否默认值标记）。
     *
     * @param value     字符串值
     * @param isDefault 是否为默认值
     */
    public StringParameter(String value, boolean isDefault) {
        super(value, isDefault);
        this.type = Type.STRING;
    }

    /**
     * 获取字符串值。
     *
     * @return 字符串值
     */
    @Override
    public String getStringValue() {
        return value;
    }
}
