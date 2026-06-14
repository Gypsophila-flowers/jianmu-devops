package dev.jianmu.secret.aggregate;

/**
 * 凭证键值对聚合根。
 * <p>
 * 属于 secret-core 模块，用于存储命名空间下的单个凭证条目。
 * 每个键值对归属于一个命名空间，通过 key 标识凭证名称，通过 value 存储凭证内容，
 * 是凭证管理领域中承载实际密钥数据的核心实体。
 * </p>
 *
 * @author Ethan Liu
 * @since 2021-04-20
 */
public class KVPair {
    /** 所属命名空间名称。 */
    private String namespaceName;
    /** 凭证键名，用于标识命名空间下的唯一凭证条目。 */
    private String key;
    /** 凭证值，存储实际的密钥或敏感数据内容。 */
    private String value;

    /**
     * 获取所属命名空间名称。
     *
     * @return 命名空间名称
     */
    public String getNamespaceName() {
        return namespaceName;
    }

    /**
     * 设置所属命名空间名称。
     *
     * @param namespaceName 命名空间名称
     */
    public void setNamespaceName(String namespaceName) {
        this.namespaceName = namespaceName;
    }

    /**
     * 获取凭证键名。
     *
     * @return 凭证键名
     */
    public String getKey() {
        return key;
    }

    /**
     * 设置凭证键名。
     *
     * @param key 凭证键名
     */
    public void setKey(String key) {
        this.key = key;
    }

    /**
     * 获取凭证值。
     *
     * @return 凭证值
     */
    public String getValue() {
        return value;
    }

    /**
     * 设置凭证值。
     *
     * @param value 凭证值
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * KVPair 构建器，用于以链式调用方式创建 KVPair 实例。
     */
    public static final class Builder {
        /** 所属命名空间名称。 */
        private String namespaceName;
        /** 凭证键名，用于标识命名空间下的唯一凭证条目。 */
        private String key;
        /** 凭证值，存储实际的密钥或敏感数据内容。 */
        private String value;

        /**
         * 私有构造方法，限制 Builder 只能通过 {@link #aKVPair()} 方法创建。
         */
        private Builder() {
        }

        /**
         * 创建一个新的 Builder 实例。
         *
         * @return 新的 Builder 实例
         */
        public static Builder aKVPair() {
            return new Builder();
        }

        /**
         * 设置所属命名空间名称。
         *
         * @param namespaceName 命名空间名称
         * @return 当前 Builder 实例，用于链式调用
         */
        public Builder namespaceName(String namespaceName) {
            this.namespaceName = namespaceName;
            return this;
        }

        /**
         * 设置凭证键名。
         *
         * @param key 凭证键名
         * @return 当前 Builder 实例，用于链式调用
         */
        public Builder key(String key) {
            this.key = key;
            return this;
        }

        /**
         * 设置凭证值。
         *
         * @param value 凭证值
         * @return 当前 Builder 实例，用于链式调用
         */
        public Builder value(String value) {
            this.value = value;
            return this;
        }

        /**
         * 基于 Builder 中设置的属性构建 KVPair 实例。
         *
         * @return 构建完成的 KVPair 实例
         */
        public KVPair build() {
            KVPair kVPair = new KVPair();
            kVPair.setNamespaceName(namespaceName);
            kVPair.setKey(key);
            kVPair.setValue(value);
            return kVPair;
        }
    }
}
