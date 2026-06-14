package dev.jianmu.node.definition.aggregate;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Shell节点定义聚合
 * <p>
 * 属于 node-definition 模块，表示 Shell 类型的节点定义。
 * 包含运行所需的镜像名称、环境变量映射以及脚本命令列表。
 * 构建时会自动生成基于 UUID 的唯一标识。
 * 使用 Builder 模式构建实例。
 * </p>
 *
 * @author Ethan Liu
 */
public class ShellNode {
    /** Shell节点唯一标识 */
    private String id;
    /** 运行镜像名称 */
    private String image;
    /** 环境变量映射 */
    private Map<String, String> environment;
    /** 脚本命令列表 */
    private List<String> script;

    /**
     * 获取Shell节点唯一标识
     *
     * @return 节点ID
     */
    public String getId() {
        return id;
    }

    /**
     * 获取运行镜像名称
     *
     * @return 镜像名称
     */
    public String getImage() {
        return image;
    }

    /**
     * 获取环境变量映射
     *
     * @return 环境变量键值对映射
     */
    public Map<String, String> getEnvironment() {
        return environment;
    }

    /**
     * 获取脚本命令列表
     *
     * @return 脚本命令列表
     */
    public List<String> getScript() {
        return script;
    }

    /**
     * ShellNode 构建器
     * <p>
     * 使用 Builder 模式构建 ShellNode 实例，支持链式调用设置各属性。
     * 构建时自动生成基于 UUID 的唯一标识。
     * </p>
     */
    public static final class Builder {
        /** 运行镜像名称 */
        private String image;
        /** 环境变量映射 */
        private Map<String, String> environment;
        /** 脚本命令列表 */
        private List<String> script;

        /**
         * 私有构造方法，限制外部直接实例化
         */
        private Builder() {
        }

        /**
         * 创建 ShellNode 构建器实例
         *
         * @return 新的 Builder 实例
         */
        public static Builder aShellNode() {
            return new Builder();
        }

        /**
         * 设置运行镜像名称
         *
         * @param image 镜像名称
         * @return 当前 Builder 实例
         */
        public Builder image(String image) {
            this.image = image;
            return this;
        }

        /**
         * 设置环境变量映射
         *
         * @param environment 环境变量键值对映射
         * @return 当前 Builder 实例
         */
        public Builder environment(Map<String, String> environment) {
            this.environment = environment;
            return this;
        }

        /**
         * 设置脚本命令列表
         *
         * @param script 脚本命令列表
         * @return 当前 Builder 实例
         */
        public Builder script(List<String> script) {
            this.script = script;
            return this;
        }

        /**
         * 构建 ShellNode 实例，自动生成基于 UUID 的唯一标识
         *
         * @return 构建完成的 ShellNode 实例
         */
        public ShellNode build() {
            ShellNode shellNode = new ShellNode();
            shellNode.id = UUID.randomUUID().toString().replace("-", "");
            shellNode.image = this.image;
            shellNode.environment = this.environment;
            shellNode.script = this.script;
            return shellNode;
        }
    }
}
