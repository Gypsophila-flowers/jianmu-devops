package dev.jianmu.workflow.aggregate.parameter;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

/**
 * 参数抽象基类，属于 workflow-core 模块参数聚合。
 * <p>
 * 表示流程中的参数，支持泛型类型。包含参数ID、类型、值和是否为默认值的标记。
 * 内部定义了 {@link Type} 枚举，提供四种参数类型的工厂方法：
 * STRING（字符串）、BOOL（布尔）、SECRET（密钥）、NUMBER（数值）。
 * </p>
 *
 * @param <T> 参数值的类型
 * @author Ethan Liu
 * @since 2021-01-21
 */
public abstract class Parameter<T> {
    /**
     * 参数类型枚举，提供各类型参数的工厂方法。
     * <p>
     * 支持四种参数类型：STRING、BOOL、SECRET、NUMBER。
     * 每种类型均提供创建参数实例和默认参数实例的方法。
     * </p>
     */
    public enum Type {
        STRING {
            @Override
            public Parameter<?> newParameter(Object value) {
                if (value == null) {
                    return defaultParameter();
                }
                if (value instanceof String) {
                    var s = (String) value;
                    var l = s.getBytes(StandardCharsets.UTF_8).length;
                    if (l > 65535) {
                        throw new ClassCastException("参数长度为" + l + "已超过最大长度(65535个字节)");
                    }
                    return new StringParameter(s);
                }
                throw new ClassCastException("参数值与类型不匹配，无法转换");
            }

            @Override
            public Parameter<?> newParameter(Object value, boolean isDefault) {
                if (value == null) {
                    return defaultParameter(isDefault);
                }
                if (value instanceof String) {
                    var s = (String) value;
                    var l = s.getBytes(StandardCharsets.UTF_8).length;
                    if (l > 65535) {
                        throw new ClassCastException("参数长度为" + l + "已超过最大长度(65535个字节)");
                    }
                    return new StringParameter(s, isDefault);
                }
                throw new ClassCastException("参数值与类型不匹配，无法转换");
            }

            @Override
            public Parameter<?> defaultParameter() {
                return new StringParameter("");
            }

            @Override
            public Parameter<?> defaultParameter(boolean isDefault) {
                return new StringParameter("", isDefault);
            }
        },
        BOOL {
            @Override
            public Parameter<?> newParameter(Object value) {
                if (value == null) {
                    return defaultParameter();
                }
                if (value instanceof Boolean) {
                    return new BoolParameter((Boolean) value);
                }
                throw new ClassCastException("参数值与类型不匹配，无法转换");
            }

            @Override
            public Parameter<?> newParameter(Object value, boolean isDefault) {
                if (value == null) {
                    return defaultParameter(isDefault);
                }
                if (value instanceof Boolean) {
                    return new BoolParameter((Boolean) value, isDefault);
                }
                throw new ClassCastException("参数值与类型不匹配，无法转换");
            }

            @Override
            public Parameter<?> defaultParameter() {
                return new BoolParameter(false);
            }

            @Override
            public Parameter<?> defaultParameter(boolean isDefault) {
                return new BoolParameter(false, isDefault);
            }
        },
        SECRET {
            @Override
            public Parameter<?> newParameter(Object value) {
                if (value == null) {
                    return defaultParameter();
                }
                if (value instanceof String) {
                    return new SecretParameter((String) value);
                }
                throw new ClassCastException("参数值与类型不匹配，无法转换");
            }

            @Override
            public Parameter<?> newParameter(Object value, boolean isDefault) {
                if (value == null) {
                    return defaultParameter(isDefault);
                }
                if (value instanceof String) {
                    return new SecretParameter((String) value, isDefault);
                }
                throw new ClassCastException("参数值与类型不匹配，无法转换");
            }

            @Override
            public Parameter<?> defaultParameter() {
                return new SecretParameter("");
            }

            @Override
            public Parameter<?> defaultParameter(boolean isDefault) {
                return new SecretParameter("", isDefault);
            }
        },
        NUMBER {
            @Override
            public Parameter<?> newParameter(Object value) {
                if (value == null) {
                    return defaultParameter();
                }
                if (value instanceof Number) {
                    return new NumberParameter(new BigDecimal(value.toString()));
                }
                throw new ClassCastException("参数值与类型不匹配，无法转换");
            }

            @Override
            public Parameter<?> newParameter(Object value, boolean isDefault) {
                if (value == null) {
                    return defaultParameter(isDefault);
                }
                if (value instanceof Number) {
                    return new NumberParameter(new BigDecimal(value.toString()), isDefault);
                }
                throw new ClassCastException("参数值与类型不匹配，无法转换");
            }

            @Override
            public Parameter<?> defaultParameter() {
                return new NumberParameter(BigDecimal.ZERO);
            }

            @Override
            public Parameter<?> defaultParameter(boolean isDefault) {
                return new NumberParameter(BigDecimal.ZERO, isDefault);
            }
        };

        /**
         * 根据名称获取参数类型枚举实例。
         *
         * @param value 类型名称字符串
         * @return 对应的参数类型枚举的Optional，若未找到则为空
         */
        public static Optional<Type> getEnumInstance(String value) {
            if (value == null || value.length() < 1) {
                return Optional.empty();
            }
            for (Type t : values()) {
                if (t.name().equalsIgnoreCase(value)) {
                    return Optional.of(t);
                }
            }
            return Optional.empty();
        }

        /**
         * 根据给定值创建参数实例。
         *
         * @param value 参数值
         * @return 参数实例
         */
        public abstract Parameter<?> newParameter(Object value);

        /**
         * 根据给定值和是否默认值标记创建参数实例。
         *
         * @param value     参数值
         * @param isDefault 是否为默认值
         * @return 参数实例
         */
        public abstract Parameter<?> newParameter(Object value, boolean isDefault);

        /**
         * 创建该类型的默认参数实例。
         *
         * @return 默认参数实例
         */
        public abstract Parameter<?> defaultParameter();

        /**
         * 创建该类型的默认参数实例（带是否默认值标记）。
         *
         * @param isDefault 是否为默认值
         * @return 默认参数实例
         */
        public abstract Parameter<?> defaultParameter(boolean isDefault);

        /**
         * 根据类型名称获取参数类型枚举。
         *
         * @param typeName 类型名称
         * @return 对应的参数类型枚举
         * @throws RuntimeException 若类型名称未找到
         */
        public static Type getTypeByName(String typeName) {
            return Arrays.stream(Type.values())
                    .filter(t -> t.name().equals(typeName))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("定义的参数类型未找到"));
        }
    }

    /** 参数唯一标识 */
    // TODO 暂时使用UUID的值
    protected final String id = UUID.randomUUID().toString().replace("-", "");
    /** 参数类型 */
    protected Type type;
    /** 参数值 */
    protected final T value;
    /** 是否为默认值 */
    protected final boolean isDefault;

    /**
     * 保护构造方法，创建非默认值参数。
     *
     * @param value 参数值
     */
    protected Parameter(T value) {
        this.value = value;
        this.isDefault = false;
    }

    /**
     * 保护构造方法，创建参数实例。
     *
     * @param value     参数值
     * @param isDefault 是否为默认值
     */
    protected Parameter(T value, boolean isDefault) {
        this.value = value;
        this.isDefault = isDefault;
    }

    /**
     * 获取参数的字符串表示值。
     *
     * @return 参数值的字符串表示
     */
    public abstract String getStringValue();

    /**
     * 获取参数ID。
     *
     * @return 参数唯一标识
     */
    public String getId() {
        return id;
    }

    /**
     * 获取参数类型。
     *
     * @return 参数类型
     */
    public Type getType() {
        return type;
    }

    /**
     * 获取参数值。
     *
     * @return 参数值
     */
    public T getValue() {
        return value;
    }

    /**
     * 判断是否为默认值。
     *
     * @return 若为默认值返回true，否则返回false
     */
    public boolean isDefault() {
        return isDefault;
    }
}
