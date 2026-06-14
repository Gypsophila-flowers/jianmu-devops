package dev.jianmu.workflow.aggregate.parameter;

/**
 * 密钥参数，属于 workflow-core 模块参数聚合。
 * <p>
 * 表示密钥类型的参数值，继承自 {@link Parameter}。
 * 密钥参数的值以字符串形式存储，用于流程中的敏感信息传递。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-04-20
 */
public class SecretParameter extends Parameter<String> {
    /**
     * 创建密钥参数实例。
     *
     * @param value 密钥值
     */
    public SecretParameter(String value) {
        super(value);
        this.type = Type.SECRET;
    }

    /**
     * 创建密钥参数实例（带是否默认值标记）。
     *
     * @param value     密钥值
     * @param isDefault 是否为默认值
     */
    public SecretParameter(String value, boolean isDefault) {
        super(value, isDefault);
        this.type = Type.SECRET;
    }

    /**
     * 获取密钥值的字符串表示。
     *
     * @return 密钥值字符串
     */
    @Override
    public String getStringValue() {
        return value;
    }
}
