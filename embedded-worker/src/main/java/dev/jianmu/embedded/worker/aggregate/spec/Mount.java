package dev.jianmu.embedded.worker.aggregate.spec;

/**
 * Docker容器挂载点配置
 *
 * <p>所属模块：embedded-worker（嵌入式Worker模块）
 *
 * <p>核心功能：定义Docker容器的单个挂载点配置，包括挂载类型、源路径、目标路径
 * 以及是否只读。对应Docker API中Mount的配置结构，使用Builder模式构建实例。
 *
 * @author Ethan Liu
 */
public class Mount {
    /** 挂载类型 */
    private MountType type;

    /** 挂载源路径（宿主机路径） */
    private String source;

    /** 挂载目标路径（容器内路径） */
    private String target;

    /** 是否只读挂载 */
    private Boolean readOnly;

    /**
     * 获取挂载类型
     *
     * @return 挂载类型
     */
    public MountType getType() {
        return type;
    }

    /**
     * 获取挂载源路径
     *
     * @return 挂载源路径
     */
    public String getSource() {
        return source;
    }

    /**
     * 获取挂载目标路径（容器内路径）
     *
     * @return 挂载目标路径
     */
    public String getTarget() {
        return target;
    }

    /**
     * 获取是否只读挂载
     *
     * @return 是否只读挂载，true表示只读
     */
    public Boolean getReadOnly() {
        return readOnly;
    }

    /**
     * Mount构建器
     *
     * <p>使用Builder模式逐步构建Mount实例，支持链式调用。
     */
    public static final class Builder {
        /** 挂载类型 */
        private MountType type;
        /** 挂载源路径（宿主机路径） */
        private String source;
        /** 挂载目标路径（容器内路径） */
        private String target;
        /** 是否只读挂载 */
        private Boolean readOnly;

        /**
         * 私有构造方法，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建Builder实例
         *
         * @return 新的Builder实例
         */
        public static Builder aMount() {
            return new Builder();
        }

        /**
         * 设置挂载类型
         *
         * @param type 挂载类型
         * @return 当前Builder实例
         */
        public Builder type(MountType type) {
            this.type = type;
            return this;
        }

        /**
         * 设置挂载源路径
         *
         * @param source 挂载源路径
         * @return 当前Builder实例
         */
        public Builder source(String source) {
            this.source = source;
            return this;
        }

        /**
         * 设置挂载目标路径（容器内路径）
         *
         * @param target 挂载目标路径
         * @return 当前Builder实例
         */
        public Builder target(String target) {
            this.target = target;
            return this;
        }

        /**
         * 设置是否只读挂载
         *
         * @param readOnly 是否只读挂载，true表示只读
         * @return 当前Builder实例
         */
        public Builder readOnly(Boolean readOnly) {
            this.readOnly = readOnly;
            return this;
        }

        /**
         * 构建Mount实例
         *
         * @return 构建完成的Mount实例
         */
        public Mount build() {
            Mount mount = new Mount();
            mount.readOnly = this.readOnly;
            mount.type = this.type;
            mount.target = this.target;
            mount.source = this.source;
            return mount;
        }
    }
}
