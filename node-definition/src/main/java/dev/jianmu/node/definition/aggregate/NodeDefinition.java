package dev.jianmu.node.definition.aggregate;

/**
 * 节点定义聚合根
 * <p>
 * 属于 node-definition 模块，表示流程中可复用的节点定义。
 * 每个节点定义包含唯一标识、名称、所属者信息、创建者信息、节点类型（DOCKER/SHELL）、
 * 描述、引用、源码链接、文档链接以及是否已废弃等元数据。
 * 使用 Builder 模式构建实例。
 * </p>
 *
 * @author Ethan Liu
 */
public class NodeDefinition {
    /**
     * 节点类型枚举
     * <p>
     * 定义节点的运行环境类型，包括 Docker 容器类型和 Shell 类型。
     * </p>
     */
    public enum Type {
        DOCKER,
        SHELL
    }

    /** 节点定义唯一标识 */
    private String id;
    /** 节点图标标识 */
    private String icon;
    /** 节点定义名称 */
    private String name;
    /** 节点所属者名称 */
    private String ownerName;
    /** 节点所属者类型 */
    private String ownerType;
    /** 节点所属者唯一引用 */
    private String ownerRef;
    /** 节点创建者名称 */
    private String creatorName;
    /** 节点创建者唯一引用 */
    private String creatorRef;
    /** 节点类型 */
    private Type type;
    /** 节点定义描述 */
    private String description;
    /** 节点定义唯一引用名称 */
    private String ref;
    /** 节点源码链接 */
    private String sourceLink;
    /** 节点文档链接 */
    private String documentLink;
    /** 是否已废弃 */
    private Boolean deprecated;

    /**
     * 获取节点定义唯一标识
     *
     * @return 节点定义ID
     */
    public String getId() {
        return id;
    }

    /**
     * 获取节点图标
     *
     * @return 图标标识
     */
    public String getIcon() {
        return icon;
    }

    /**
     * 获取节点定义名称
     *
     * @return 节点定义名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取节点所属者名称
     *
     * @return 所属者名称
     */
    public String getOwnerName() {
        return ownerName;
    }

    /**
     * 获取节点所属者类型
     *
     * @return 所属者类型
     */
    public String getOwnerType() {
        return ownerType;
    }

    /**
     * 获取节点所属者唯一引用
     *
     * @return 所属者引用
     */
    public String getOwnerRef() {
        return ownerRef;
    }

    /**
     * 获取节点创建者名称
     *
     * @return 创建者名称
     */
    public String getCreatorName() {
        return creatorName;
    }

    /**
     * 获取节点创建者唯一引用
     *
     * @return 创建者引用
     */
    public String getCreatorRef() {
        return creatorRef;
    }

    /**
     * 获取节点类型
     *
     * @return 节点类型枚举值
     */
    public Type getType() {
        return type;
    }

    /**
     * 获取节点定义描述
     *
     * @return 节点描述信息
     */
    public String getDescription() {
        return description;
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
     * 获取节点源码链接
     *
     * @return 源码链接地址
     */
    public String getSourceLink() {
        return sourceLink;
    }

    /**
     * 获取节点文档链接
     *
     * @return 文档链接地址
     */
    public String getDocumentLink() {
        return documentLink;
    }

    /**
     * 获取节点是否已废弃
     *
     * @return 是否已废弃，true 表示已废弃
     */
    public Boolean getDeprecated() {
        return this.deprecated;
    }

    /**
     * NodeDefinition 构建器
     * <p>
     * 使用 Builder 模式构建 NodeDefinition 实例，支持链式调用设置各属性。
     * </p>
     */
    public static final class Builder {
        /** 节点定义唯一标识 */
        private String id;
        /** 节点图标标识 */
        private String icon;
        /** 节点定义名称 */
        private String name;
        /** 节点所属者名称 */
        private String ownerName;
        /** 节点所属者类型 */
        private String ownerType;
        /** 节点所属者唯一引用 */
        private String ownerRef;
        /** 节点创建者名称 */
        private String creatorName;
        /** 节点创建者唯一引用 */
        private String creatorRef;
        /** 节点类型 */
        private Type type;
        /** 节点定义描述 */
        private String description;
        /** 节点定义唯一引用名称 */
        private String ref;
        /** 节点源码链接 */
        private String sourceLink;
        /** 节点文档链接 */
        private String documentLink;
        /** 是否已废弃 */
        private Boolean deprecated;

        /**
         * 私有构造方法，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 NodeDefinition 构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aNodeDefinition() {
            return new Builder();
        }

        /**
         * 设置节点定义唯一标识
         *
         * @param id 节点定义ID
         * @return 当前 Builder 实例
         */
        public Builder id(String id) {
            this.id = id;
            return this;
        }

        /**
         * 设置节点图标
         *
         * @param icon 图标标识
         * @return 当前 Builder 实例
         */
        public Builder icon(String icon) {
            this.icon = icon;
            return this;
        }

        /**
         * 设置节点定义名称
         *
         * @param name 节点定义名称
         * @return 当前 Builder 实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置节点所属者名称
         *
         * @param ownerName 所属者名称
         * @return 当前 Builder 实例
         */
        public Builder ownerName(String ownerName) {
            this.ownerName = ownerName;
            return this;
        }

        /**
         * 设置节点所属者类型
         *
         * @param ownerType 所属者类型
         * @return 当前 Builder 实例
         */
        public Builder ownerType(String ownerType) {
            this.ownerType = ownerType;
            return this;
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
         * 设置节点创建者名称
         *
         * @param creatorName 创建者名称
         * @return 当前 Builder 实例
         */
        public Builder creatorName(String creatorName) {
            this.creatorName = creatorName;
            return this;
        }

        /**
         * 设置节点创建者唯一引用
         *
         * @param creatorRef 创建者引用
         * @return 当前 Builder 实例
         */
        public Builder creatorRef(String creatorRef) {
            this.creatorRef = creatorRef;
            return this;
        }

        /**
         * 设置节点类型
         *
         * @param type 节点类型枚举值
         * @return 当前 Builder 实例
         */
        public Builder type(Type type) {
            this.type = type;
            return this;
        }

        /**
         * 设置节点定义描述
         *
         * @param description 节点描述信息
         * @return 当前 Builder 实例
         */
        public Builder description(String description) {
            this.description = description;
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
         * 设置节点源码链接
         *
         * @param sourceLink 源码链接地址
         * @return 当前 Builder 实例
         */
        public Builder sourceLink(String sourceLink) {
            this.sourceLink = sourceLink;
            return this;
        }

        /**
         * 设置节点文档链接
         *
         * @param documentLink 文档链接地址
         * @return 当前 Builder 实例
         */
        public Builder documentLink(String documentLink) {
            this.documentLink = documentLink;
            return this;
        }

        /**
         * 设置节点是否已废弃
         *
         * @param deprecated 是否已废弃
         * @return 当前 Builder 实例
         */
        public Builder deprecated(Boolean deprecated) {
            this.deprecated = deprecated;
            return this;
        }

        /**
         * 构建 NodeDefinition 实例
         *
         * @return 构建完成的 NodeDefinition 实例
         */
        public NodeDefinition build() {
            NodeDefinition nodeDefinition = new NodeDefinition();
            nodeDefinition.id = this.id;
            nodeDefinition.name = this.name;
            nodeDefinition.documentLink = this.documentLink;
            nodeDefinition.icon = this.icon;
            nodeDefinition.type = this.type;
            nodeDefinition.ownerType = this.ownerType;
            nodeDefinition.ref = this.ref;
            nodeDefinition.description = this.description;
            nodeDefinition.creatorRef = this.creatorRef;
            nodeDefinition.ownerName = this.ownerName;
            nodeDefinition.ownerRef = this.ownerRef;
            nodeDefinition.sourceLink = this.sourceLink;
            nodeDefinition.creatorName = this.creatorName;
            nodeDefinition.deprecated = this.deprecated;
            return nodeDefinition;
        }
    }
}
