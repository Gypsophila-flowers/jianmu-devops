package dev.jianmu.workflow.aggregate.parameter;

/**
 * 布尔参数，属于 workflow-core 模块参数聚合。
 * <p>
 * 表示布尔类型的参数值，继承自 {@link Parameter}。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-04-20
 */
public class BoolParameter extends Parameter<Boolean> {
    /**
     * 创建布尔参数实例。
     *
     * @param value 布尔值
     */
    public BoolParameter(Boolean value) {
        super(value);
        this.type = Type.BOOL;
    }

    /**
     * 创建布尔参数实例（带是否默认值标记）。
     *
     * @param value     布尔值
     * @param isDefault 是否为默认值
     */
    public BoolParameter(Boolean value, boolean isDefault) {
        super(value, isDefault);
        this.type = Type.BOOL;
    }

    /**
     * 获取布尔值的字符串表示。
     *
     * @return 布尔值的字符串表示
     */
    @Override
    public String getStringValue() {
        return String.valueOf(value);
    }
}
