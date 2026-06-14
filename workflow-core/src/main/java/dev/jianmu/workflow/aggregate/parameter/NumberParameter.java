package dev.jianmu.workflow.aggregate.parameter;

import java.math.BigDecimal;

/**
 * 数值参数，属于 workflow-core 模块参数聚合。
 * <p>
 * 表示数值类型的参数值，使用 {@link BigDecimal} 精确表示数值，继承自 {@link Parameter}。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-04-20
 */
public class NumberParameter extends Parameter<BigDecimal> {
    /**
     * 创建数值参数实例。
     *
     * @param value 数值
     */
    public NumberParameter(BigDecimal value) {
        super(value);
        this.type = Type.NUMBER;
    }

    /**
     * 创建数值参数实例（带是否默认值标记）。
     *
     * @param value     数值
     * @param isDefault 是否为默认值
     */
    public NumberParameter(BigDecimal value, boolean isDefault) {
        super(value, isDefault);
        this.type = Type.NUMBER;
    }

    /**
     * 获取数值的字符串表示（不使用科学计数法）。
     *
     * @return 数值的纯字符串表示
     */
    @Override
    public String getStringValue() {
        return value.toPlainString();
    }
}
