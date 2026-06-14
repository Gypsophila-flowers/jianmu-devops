package dev.jianmu.secret.aggregate;

import java.time.LocalDateTime;

/**
 * 命名空间聚合根。
 * <p>
 * 属于 secret-core 模块，用于对凭证键值对进行逻辑分组和隔离。
 * 每个命名空间拥有唯一的名称和描述信息，并记录创建时间与最后修改时间，
 * 是凭证管理领域中组织和管理密钥的核心实体。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-04-20
 */
public class Namespace {
    /** 命名空间名称，作为命名空间的唯一标识。 */
    private String name;
    /** 命名空间描述信息，用于说明该命名空间的用途。 */
    private String description;
    /** 命名空间创建时间，默认为实例化时的当前时间。 */
    private LocalDateTime createdTime = LocalDateTime.now();
    /** 命名空间最后修改时间，在调用 {@link #setLastModifiedTime()} 时更新。 */
    private LocalDateTime lastModifiedTime;

    /**
     * 获取命名空间名称。
     *
     * @return 命名空间名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取命名空间描述信息。
     *
     * @return 命名空间描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 设置命名空间名称。
     *
     * @param name 命名空间名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 设置命名空间描述信息。
     *
     * @param description 命名空间描述
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * 将最后修改时间设置为当前时间。
     */
    public void setLastModifiedTime() {
        this.lastModifiedTime = LocalDateTime.now();
    }

    /**
     * 获取命名空间创建时间。
     *
     * @return 创建时间
     */
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    /**
     * 获取命名空间最后修改时间。
     *
     * @return 最后修改时间，若未修改过则为 null
     */
    public LocalDateTime getLastModifiedTime() {
        return lastModifiedTime;
    }


    /**
     * Namespace 构建器，用于以链式调用方式创建 Namespace 实例。
     */
    public static final class Builder {
        /** 命名空间名称，作为命名空间的唯一标识。 */
        private String name;
        /** 命名空间描述信息，用于说明该命名空间的用途。 */
        private String description;

        /**
         * 私有构造方法，限制 Builder 只能通过 {@link #aNamespace()} 方法创建。
         */
        private Builder() {
        }

        /**
         * 创建一个新的 Builder 实例。
         *
         * @return 新的 Builder 实例
         */
        public static Builder aNamespace() {
            return new Builder();
        }

        /**
         * 设置命名空间名称。
         *
         * @param name 命名空间名称
         * @return 当前 Builder 实例，用于链式调用
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置命名空间描述信息。
         *
         * @param description 命名空间描述
         * @return 当前 Builder 实例，用于链式调用
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 基于 Builder 中设置的属性构建 Namespace 实例。
         *
         * @return 构建完成的 Namespace 实例
         */
        public Namespace build() {
            Namespace namespace = new Namespace();
            namespace.setName(name);
            namespace.setDescription(description);
            return namespace;
        }
    }
}
