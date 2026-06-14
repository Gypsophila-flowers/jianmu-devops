package dev.jianmu.node.definition.event;

/**
 * 节点更新事件
 * <p>
 * 属于 node-definition 模块，当节点定义被更新时触发此事件。
 * 事件携带更新后节点的所属者引用、节点引用、版本号以及节点规格定义信息，
 * 用于通知其他模块进行相应的同步或缓存刷新操作。
 * 使用 Builder 模式构建实例。
 * </p>
 *
 * @author Ethan Liu
 */
public class NodeUpdatedEvent {
    /** 节点所属者唯一引用 */
    private String ownerRef;
    /** 节点定义唯一引用名称 */
    private String ref;
    /** 更新后节点的版本号 */
    private String version;
    /** 节点规格定义 */
    private String spec;

    /**
     * 获取节点所属者唯一引用
     *
     * @return 所属者引用
     */
    public String getOwnerRef() {
        return ownerRef;
    }

    /**
     * 获取节点定义唯一引用名称
     *
     * @return 节点引用名称
     */
    public String getRef() {
        return ref;
    }

    /**
     * 获取更新后节点的版本号
     *
     * @return 版本号字符串
     */
    public String getVersion() {
        return version;
    }

    /**
     * 获取节点规格定义
     *
     * @return 节点规格字符串
     */
    public String getSpec() {
        return spec;
    }


    /**
     * NodeUpdatedEvent 构建器
     * <p>
     * 使用 Builder 模式构建 NodeUpdatedEvent 实例，支持链式调用设置各属性。
     * </p>
     */
    public static final class Builder {
        /** 节点所属者唯一引用 */
        private String ownerRef;
        /** 节点定义唯一引用名称 */
        private String ref;
        /** 更新后节点的版本号 */
        private String version;
        /** 节点规格定义 */
        private String spec;

        /**
         * 私有构造方法，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 NodeUpdatedEvent 构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aNodeUpdatedEvent() {
            return new Builder();
        }

        /**
         * 设置节点所属者唯一引用
         *
         * @param ownerRef 所属者引用
         * @return 当前 Builder 实例
         */
        public Builder ownerRef(String ownerRef) {
            this.ownerRef = ownerRef;
            return this;
        }

        /**
         * 设置节点定义唯一引用名称
         *
         * @param ref 节点引用名称
         * @return 当前 Builder 实例
         */
        public Builder ref(String ref) {
            this.ref = ref;
            return this;
        }

        /**
         * 设置更新后节点的版本号
         *
         * @param version 版本号字符串
         * @return 当前 Builder 实例
         */
        public Builder version(String version) {
            this.version = version;
            return this;
        }

        /**
         * 设置节点规格定义
         *
         * @param spec 节点规格字符串
         * @return 当前 Builder 实例
         */
        public Builder spec(String spec) {
            this.spec = spec;
            return this;
        }

        /**
         * 构建 NodeUpdatedEvent 实例
         *
         * @return 构建完成的 NodeUpdatedEvent 实例
         */
        public NodeUpdatedEvent build() {
            NodeUpdatedEvent nodeUpdatedEvent = new NodeUpdatedEvent();
            nodeUpdatedEvent.ref = this.ref;
            nodeUpdatedEvent.spec = this.spec;
            nodeUpdatedEvent.version = this.version;
            nodeUpdatedEvent.ownerRef = this.ownerRef;
            return nodeUpdatedEvent;
        }
    }
}
