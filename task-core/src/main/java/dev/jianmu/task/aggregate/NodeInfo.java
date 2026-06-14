package dev.jianmu.task.aggregate;

/**
 * 节点信息值对象，属于 task-core 模块。
 * <p>
 * 描述任务节点的元数据信息，包括节点名称、描述、图标、所有者信息、
 * 创建者信息、源码链接、文档链接、节点类型和Worker类型等。
 * 作为 TaskInstance 中的节点定义快照，用于记录任务创建时的节点信息。
 * </p>
 *
 * @author Ethan Liu
 */
public class NodeInfo {
    /** 节点名称 */
    private String name;
    /** 节点描述 */
    private String description;
    /** 节点图标 */
    private String icon;
    /** 所有者名称 */
    private String ownerName;
    /** 所有者类型 */
    private String ownerType;
    /** 所有者引用 */
    private String ownerRef;
    /** 创建者名称 */
    private String creatorName;
    /** 创建者引用 */
    private String creatorRef;
    /** 源码链接 */
    private String sourceLink;
    /** 文档链接 */
    private String documentLink;
    /** 节点类型 */
    private String type;
    /** Worker类型 */
    private String workerType;

    /**
     * 获取节点名称
     *
     * @return 节点名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取节点描述
     *
     * @return 节点描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取节点图标
     *
     * @return 节点图标
     */
    public String getIcon() {
        return icon;
    }

    /**
     * 获取所有者名称
     *
     * @return 所有者名称
     */
    public String getOwnerName() {
        return ownerName;
    }

    /**
     * 获取所有者类型
     *
     * @return 所有者类型
     */
    public String getOwnerType() {
        return ownerType;
    }

    /**
     * 获取所有者引用
     *
     * @return 所有者引用
     */
    public String getOwnerRef() {
        return ownerRef;
    }

    /**
     * 获取创建者名称
     *
     * @return 创建者名称
     */
    public String getCreatorName() {
        return creatorName;
    }

    /**
     * 获取创建者引用
     *
     * @return 创建者引用
     */
    public String getCreatorRef() {
        return creatorRef;
    }

    /**
     * 获取源码链接
     *
     * @return 源码链接
     */
    public String getSourceLink() {
        return sourceLink;
    }

    /**
     * 获取文档链接
     *
     * @return 文档链接
     */
    public String getDocumentLink() {
        return documentLink;
    }

    /**
     * 获取节点类型
     *
     * @return 节点类型
     */
    public String getType() {
        return type;
    }

    /**
     * 获取Worker类型
     *
     * @return Worker类型
     */
    public String getWorkerType() {
        return workerType;
    }

    /**
     * NodeInfo 的构建器，用于创建 NodeInfo 实例。
     * <p>
     * 采用建造者模式，支持链式调用设置各属性值，最终通过 {@link #build()} 构建实例。
     * </p>
     */
    public static final class Builder {
        /** 节点名称 */
        private String name;
        /** 节点描述 */
        private String description;
        /** 节点图标 */
        private String icon;
        /** 所有者名称 */
        private String ownerName;
        /** 所有者类型 */
        private String ownerType;
        /** 所有者引用 */
        private String ownerRef;
        /** 创建者名称 */
        private String creatorName;
        /** 创建者引用 */
        private String creatorRef;
        /** 源码链接 */
        private String sourceLink;
        /** 文档链接 */
        private String documentLink;
        /** 节点类型 */
        private String type;
        /** Worker类型 */
        private String workerType;

        /**
         * 私有构造器，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 NodeInfo 构建器实例
         *
         * @return 新的构建器实例
         */
        public static Builder aNodeDef() {
            return new Builder();
        }

        /**
         * 设置节点名称
         *
         * @param name 节点名称
         * @return 当前构建器实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置节点描述
         *
         * @param description 节点描述
         * @return 当前构建器实例
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 设置节点图标
         *
         * @param icon 节点图标
         * @return 当前构建器实例
         */
        public Builder icon(String icon) {
            this.icon = icon;
            return this;
        }

        /**
         * 设置所有者名称
         *
         * @param ownerName 所有者名称
         * @return 当前构建器实例
         */
        public Builder ownerName(String ownerName) {
            this.ownerName = ownerName;
            return this;
        }

        /**
         * 设置所有者类型
         *
         * @param ownerType 所有者类型
         * @return 当前构建器实例
         */
        public Builder ownerType(String ownerType) {
            this.ownerType = ownerType;
            return this;
        }

        /**
         * 设置所有者引用
         *
         * @param ownerRef 所有者引用
         * @return 当前构建器实例
         */
        public Builder ownerRef(String ownerRef) {
            this.ownerRef = ownerRef;
            return this;
        }

        /**
         * 设置创建者名称
         *
         * @param creatorName 创建者名称
         * @return 当前构建器实例
         */
        public Builder creatorName(String creatorName) {
            this.creatorName = creatorName;
            return this;
        }

        /**
         * 设置创建者引用
         *
         * @param creatorRef 创建者引用
         * @return 当前构建器实例
         */
        public Builder creatorRef(String creatorRef) {
            this.creatorRef = creatorRef;
            return this;
        }

        /**
         * 设置源码链接
         *
         * @param sourceLink 源码链接
         * @return 当前构建器实例
         */
        public Builder sourceLink(String sourceLink) {
            this.sourceLink = sourceLink;
            return this;
        }

        /**
         * 设置文档链接
         *
         * @param documentLink 文档链接
         * @return 当前构建器实例
         */
        public Builder documentLink(String documentLink) {
            this.documentLink = documentLink;
            return this;
        }

        /**
         * 设置节点类型
         *
         * @param type 节点类型
         * @return 当前构建器实例
         */
        public Builder type(String type) {
            this.type = type;
            return this;
        }

        /**
         * 设置Worker类型
         *
         * @param workerType Worker类型
         * @return 当前构建器实例
         */
        public Builder workerType(String workerType) {
            this.workerType = workerType;
            return this;
        }

        /**
         * 构建 NodeInfo 实例
         *
         * @return 构建完成的 NodeInfo 实例
         */
        public NodeInfo build() {
            NodeInfo nodeInfo = new NodeInfo();
            nodeInfo.description = this.description;
            nodeInfo.ownerName = this.ownerName;
            nodeInfo.name = this.name;
            nodeInfo.sourceLink = this.sourceLink;
            nodeInfo.type = this.type;
            nodeInfo.ownerType = this.ownerType;
            nodeInfo.documentLink = this.documentLink;
            nodeInfo.ownerRef = this.ownerRef;
            nodeInfo.workerType = this.workerType;
            nodeInfo.icon = this.icon;
            nodeInfo.creatorName = this.creatorName;
            nodeInfo.creatorRef = this.creatorRef;
            return nodeInfo;
        }
    }
}
