package dev.jianmu.node.definition.aggregate;

import java.util.ArrayList;
import java.util.List;

/**
 * 节点定义版本聚合
 * <p>
 * 属于 node-definition 模块，表示节点定义的特定版本。
 * 每个版本包含唯一标识、所属者引用、节点引用、描述、创建者信息、版本号、
 * 结果文件路径、输入参数列表、输出参数列表以及节点规格定义。
 * 使用 Builder 模式构建实例。
 * </p>
 *
 * @author Ethan Liu
 */
public class NodeDefinitionVersion {

    /** 节点定义版本唯一标识 */
    private String id;
    /** 节点所属者唯一引用 */
    private String ownerRef;
    /** 节点定义唯一引用名称 */
    private String ref;
    /** 节点定义版本描述 */
    private String description;
    /** 节点定义版本创建者名称 */
    private String creatorName;
    /** 节点定义版本创建者唯一引用 */
    private String creatorRef;
    /** 版本号 */
    private String version;
    /** 结果文件路径 */
    private String resultFile;

    /** 输入参数列表 */
    private List<NodeParameter> inputParameters = new ArrayList<>();
    /** 输出参数列表 */
    private List<NodeParameter> outputParameters = new ArrayList<>();

    /** 节点规格定义 */
    private String spec;

    /**
     * 获取节点定义版本唯一标识
     *
     * @return 版本ID
     */
    public String getId() {
        return id;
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
     * 获取节点定义唯一引用名称
     *
     * @return 节点引用名称
     */
    public String getRef() {
        return ref;
    }

    /**
     * 获取节点定义版本描述
     *
     * @return 版本描述信息
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取节点定义版本创建者名称
     *
     * @return 创建者名称
     */
    public String getCreatorName() {
        return creatorName;
    }

    /**
     * 获取节点定义版本创建者唯一引用
     *
     * @return 创建者引用
     */
    public String getCreatorRef() {
        return creatorRef;
    }

    /**
     * 获取版本号
     *
     * @return 版本号字符串
     */
    public String getVersion() {
        return version;
    }

    /**
     * 获取结果文件路径
     *
     * @return 结果文件路径
     */
    public String getResultFile() {
        return resultFile;
    }

    /**
     * 获取输入参数列表
     *
     * @return 输入参数列表
     */
    public List<NodeParameter> getInputParameters() {
        return inputParameters;
    }

    /**
     * 获取输出参数列表
     *
     * @return 输出参数列表
     */
    public List<NodeParameter> getOutputParameters() {
        return outputParameters;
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
     * NodeDefinitionVersion 构建器
     * <p>
     * 使用 Builder 模式构建 NodeDefinitionVersion 实例，支持链式调用设置各属性。
     * </p>
     */
    public static final class Builder {
        /** 节点定义版本唯一标识 */
        private String id;
        /** 节点所属者唯一引用 */
        private String ownerRef;
        /** 节点定义唯一引用名称 */
        private String ref;
        /** 节点定义版本描述 */
        private String description;
        /** 节点定义版本创建者名称 */
        private String creatorName;
        /** 节点定义版本创建者唯一引用 */
        private String creatorRef;
        /** 版本号 */
        private String version;
        /** 结果文件路径 */
        private String resultFile;
        /** 输入参数列表 */
        private List<NodeParameter> inputParameters = new ArrayList<>();
        /** 输出参数列表 */
        private List<NodeParameter> outputParameters = new ArrayList<>();
        /** 节点规格定义 */
        private String spec;

        /**
         * 私有构造方法，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 NodeDefinitionVersion 构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aNodeDefinitionVersion() {
            return new Builder();
        }

        /**
         * 设置节点定义版本唯一标识
         *
         * @param id 版本ID
         * @return 当前 Builder 实例
         */
        public Builder id(String id) {
            this.id = id;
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
         * 设置节点定义版本描述
         *
         * @param description 版本描述信息
         * @return 当前 Builder 实例
         */
        public Builder description(String description) {
            this.description = description;
            return this;
        }

        /**
         * 设置节点定义版本创建者名称
         *
         * @param creatorName 创建者名称
         * @return 当前 Builder 实例
         */
        public Builder creatorName(String creatorName) {
            this.creatorName = creatorName;
            return this;
        }

        /**
         * 设置节点定义版本创建者唯一引用
         *
         * @param creatorRef 创建者引用
         * @return 当前 Builder 实例
         */
        public Builder creatorRef(String creatorRef) {
            this.creatorRef = creatorRef;
            return this;
        }

        /**
         * 设置版本号
         *
         * @param version 版本号字符串
         * @return 当前 Builder 实例
         */
        public Builder version(String version) {
            this.version = version;
            return this;
        }

        /**
         * 设置结果文件路径
         *
         * @param resultFile 结果文件路径
         * @return 当前 Builder 实例
         */
        public Builder resultFile(String resultFile) {
            this.resultFile = resultFile;
            return this;
        }

        /**
         * 设置输入参数列表
         *
         * @param inputParameters 输入参数列表
         * @return 当前 Builder 实例
         */
        public Builder inputParameters(List<NodeParameter> inputParameters) {
            this.inputParameters = inputParameters;
            return this;
        }

        /**
         * 设置输出参数列表
         *
         * @param outputParameters 输出参数列表
         * @return 当前 Builder 实例
         */
        public Builder outputParameters(List<NodeParameter> outputParameters) {
            this.outputParameters = outputParameters;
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
         * 构建 NodeDefinitionVersion 实例
         *
         * @return 构建完成的 NodeDefinitionVersion 实例
         */
        public NodeDefinitionVersion build() {
            NodeDefinitionVersion nodeDefinitionVersion = new NodeDefinitionVersion();
            nodeDefinitionVersion.id = this.id;
            nodeDefinitionVersion.outputParameters = this.outputParameters;
            nodeDefinitionVersion.creatorRef = this.creatorRef;
            nodeDefinitionVersion.inputParameters = this.inputParameters;
            nodeDefinitionVersion.version = this.version;
            nodeDefinitionVersion.ownerRef = this.ownerRef;
            nodeDefinitionVersion.ref = this.ref;
            nodeDefinitionVersion.creatorName = this.creatorName;
            nodeDefinitionVersion.spec = this.spec;
            nodeDefinitionVersion.resultFile = this.resultFile;
            nodeDefinitionVersion.description = this.description;
            return nodeDefinitionVersion;
        }
    }
}
