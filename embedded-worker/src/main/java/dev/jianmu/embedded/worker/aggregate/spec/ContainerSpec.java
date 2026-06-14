package dev.jianmu.embedded.worker.aggregate.spec;

import java.util.List;
import java.util.Map;

/**
 * 容器规格定义
 *
 * <p>所属模块：embedded-worker（嵌入式Worker模块）
 *
 * <p>核心功能：定义Docker容器的完整创建规格，包括容器名称、主机名、域名、用户、
 * 环境变量、执行命令、入口点、镜像、工作目录、网络配置、停止信号、
 * 主机配置及标签等。对应Docker Container Create API的请求体结构，
 * 使用Builder模式构建实例。
 *
 * @author Ethan Liu
 */
public class ContainerSpec {
    /** 容器名称 */
    private String name;
    /** 容器主机名 */
    private String hostName;
    /** 容器域名 */
    private String domainName;
    /** 容器内执行用户 */
    private String user;
    /** 环境变量数组 */
    private String[] env;
    /** 容器执行命令数组 */
    private String[] cmd;
    /** 容器入口点数组 */
    private String[] entrypoint;
    /** 镜像名称 */
    private String image;
    /** 容器工作目录 */
    private String workingDir;
    /** OnBuild指令列表 */
    private List<String> onBuild;
    /** 是否禁用网络 */
    private Boolean networkDisabled;
    /** 停止信号 */
    private String stopSignal;
    /** 停止超时时间（秒） */
    private Integer stopTimeout;
    /** 主机配置 */
    private HostConfig hostConfig = new HostConfig();
    /** 容器标签键值对 */
    private Map<String, String> labels;
    /** Shell命令格式列表 */
    private List<String> shell;

    /**
     * 获取容器名称
     *
     * @return 容器名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取容器主机名
     *
     * @return 容器主机名
     */
    public String getHostName() {
        return hostName;
    }

    /**
     * 获取容器域名
     *
     * @return 容器域名
     */
    public String getDomainName() {
        return domainName;
    }

    /**
     * 获取容器内执行用户
     *
     * @return 容器内执行用户
     */
    public String getUser() {
        return user;
    }

    /**
     * 获取环境变量数组
     *
     * @return 环境变量数组
     */
    public String[] getEnv() {
        return env;
    }

    /**
     * 获取容器执行命令数组
     *
     * @return 容器执行命令数组
     */
    public String[] getCmd() {
        return cmd;
    }

    /**
     * 获取容器入口点数组
     *
     * @return 容器入口点数组
     */
    public String[] getEntrypoint() {
        return entrypoint;
    }

    /**
     * 获取镜像名称（不含镜像仓库前缀）
     *
     * @return 镜像名称
     */
    public String getImage() {
        return image;
    }

    /**
     * 获取带镜像仓库前缀的完整镜像名称
     *
     * <p>根据镜像名称的格式自动拼接镜像仓库地址：
     * <ul>
     *   <li>若mirror为null，直接返回原始镜像名称</li>
     *   <li>若镜像名称包含"/"，视为带命名空间的镜像，拼接为 mirror/image</li>
     *   <li>若镜像名称包含":"，视为已带标签的官方镜像，拼接为 mirror/library/image</li>
     *   <li>否则视为官方镜像，拼接为 mirror/library/image:latest</li>
     * </ul>
     *
     * @param mirror 镜像仓库地址，为null时返回原始镜像名称
     * @return 拼接后的完整镜像名称
     */
    public String getImage(String mirror) {
        if (null == mirror) {
            return this.image;
        }
        if (this.image.contains("/")) {
            return mirror + "/" + this.image;
        }
        if (this.image.contains(":")) {
            return mirror + "/library/" + this.image;
        }
        return mirror + "/library/" + this.image + ":latest";
    }

    /**
     * 获取容器工作目录
     *
     * @return 容器工作目录
     */
    public String getWorkingDir() {
        return workingDir;
    }

    /**
     * 获取OnBuild指令列表
     *
     * @return OnBuild指令列表
     */
    public List<String> getOnBuild() {
        return onBuild;
    }

    /**
     * 获取是否禁用网络
     *
     * @return 是否禁用网络，true表示禁用
     */
    public Boolean getNetworkDisabled() {
        return networkDisabled;
    }

    /**
     * 获取停止信号
     *
     * @return 停止信号
     */
    public String getStopSignal() {
        return stopSignal;
    }

    /**
     * 获取停止超时时间（秒）
     *
     * @return 停止超时时间
     */
    public Integer getStopTimeout() {
        return stopTimeout;
    }

    /**
     * 获取主机配置
     *
     * @return 主机配置
     */
    public HostConfig getHostConfig() {
        return hostConfig;
    }

    /**
     * 获取容器标签
     *
     * @return 容器标签键值对
     */
    public Map<String, String> getLabels() {
        return labels;
    }

    /**
     * 获取Shell命令格式
     *
     * @return Shell命令格式列表
     */
    public List<String> getShell() {
        return shell;
    }

    /**
     * 创建ContainerSpec构建器
     *
     * @return 新的Builder实例
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * ContainerSpec构建器
     *
     * <p>使用Builder模式逐步构建ContainerSpec实例，支持链式调用。
     */
    public static class Builder {
        /** 容器名称 */
        private String name;
        /** 容器主机名 */
        private String hostName;
        /** 容器域名 */
        private String domainName;
        /** 容器内执行用户 */
        private String user;
        /** 环境变量数组 */
        private String[] env;
        /** 容器执行命令数组 */
        private String[] cmd;
        /** 容器入口点数组 */
        private String[] entrypoint;
        /** 镜像名称 */
        private String image;
        /** 容器工作目录 */
        private String workingDir;
        /** OnBuild指令列表 */
        private List<String> onBuild;
        /** 是否禁用网络 */
        private Boolean networkDisabled;
        /** 停止信号 */
        private String stopSignal;
        /** 停止超时时间（秒） */
        private Integer stopTimeout;
        /** 主机配置 */
        private HostConfig hostConfig = new HostConfig();
        /** 容器标签键值对 */
        private Map<String, String> labels;
        /** Shell命令格式列表 */
        private List<String> shell;

        /**
         * 设置容器名称
         *
         * @param name 容器名称
         * @return 当前Builder实例
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 设置容器主机名
         *
         * @param hostName 容器主机名
         * @return 当前Builder实例
         */
        public Builder hostName(String hostName) {
            this.hostName = hostName;
            return this;
        }

        /**
         * 设置容器域名
         *
         * @param domainName 容器域名
         * @return 当前Builder实例
         */
        public Builder domainName(String domainName) {
            this.domainName = domainName;
            return this;
        }

        /**
         * 设置容器内执行用户
         *
         * @param user 容器内执行用户
         * @return 当前Builder实例
         */
        public Builder user(String user) {
            this.user = user;
            return this;
        }

        /**
         * 设置环境变量数组
         *
         * @param env 环境变量数组
         * @return 当前Builder实例
         */
        public Builder env(String[] env) {
            this.env = env;
            return this;
        }

        /**
         * 设置容器执行命令数组
         *
         * @param cmd 容器执行命令数组
         * @return 当前Builder实例
         */
        public Builder cmd(String[] cmd) {
            this.cmd = cmd;
            return this;
        }

        /**
         * 设置容器入口点数组
         *
         * @param entrypoint 容器入口点数组
         * @return 当前Builder实例
         */
        public Builder entrypoint(String[] entrypoint) {
            this.entrypoint = entrypoint;
            return this;
        }

        /**
         * 设置镜像名称
         *
         * @param image 镜像名称
         * @return 当前Builder实例
         */
        public Builder image(String image) {
            this.image = image;
            return this;
        }

        /**
         * 设置容器工作目录
         *
         * @param workingDir 容器工作目录
         * @return 当前Builder实例
         */
        public Builder workingDir(String workingDir) {
            this.workingDir = workingDir;
            return this;
        }

        /**
         * 设置OnBuild指令列表
         *
         * @param onBuild OnBuild指令列表
         * @return 当前Builder实例
         */
        public Builder onBuild(List<String> onBuild) {
            this.onBuild = onBuild;
            return this;
        }

        /**
         * 设置是否禁用网络
         *
         * @param networkDisabled 是否禁用网络，true表示禁用
         * @return 当前Builder实例
         */
        public Builder networkDisabled(Boolean networkDisabled) {
            this.networkDisabled = networkDisabled;
            return this;
        }

        /**
         * 设置停止信号
         *
         * @param stopSignal 停止信号
         * @return 当前Builder实例
         */
        public Builder stopSignal(String stopSignal) {
            this.stopSignal = stopSignal;
            return this;
        }

        /**
         * 设置停止超时时间
         *
         * @param stopTimeout 停止超时时间（秒）
         * @return 当前Builder实例
         */
        public Builder stopTimeout(Integer stopTimeout) {
            this.stopTimeout = stopTimeout;
            return this;
        }

        /**
         * 设置主机配置
         *
         * @param hostConfig 主机配置
         * @return 当前Builder实例
         */
        public Builder hostConfig(HostConfig hostConfig) {
            this.hostConfig = hostConfig;
            return this;
        }

        /**
         * 设置容器标签
         *
         * @param labels 容器标签键值对
         * @return 当前Builder实例
         */
        public Builder labels(Map<String, String> labels) {
            this.labels = labels;
            return this;
        }

        /**
         * 设置Shell命令格式
         *
         * @param shell Shell命令格式列表
         * @return 当前Builder实例
         */
        public Builder shell(List<String> shell) {
            this.shell = shell;
            return this;
        }

        /**
         * 构建ContainerSpec实例
         *
         * @return 构建完成的ContainerSpec实例
         */
        public ContainerSpec build() {
            ContainerSpec containerSpec = new ContainerSpec();
            containerSpec.onBuild = this.onBuild;
            containerSpec.user = this.user;
            containerSpec.shell = this.shell;
            containerSpec.stopTimeout = this.stopTimeout;
            containerSpec.labels = this.labels;
            containerSpec.name = this.name;
            containerSpec.image = this.image;
            containerSpec.domainName = this.domainName;
            containerSpec.cmd = this.cmd;
            containerSpec.hostConfig = this.hostConfig;
            containerSpec.env = this.env;
            containerSpec.entrypoint = this.entrypoint;
            containerSpec.hostName = this.hostName;
            containerSpec.workingDir = this.workingDir;
            containerSpec.networkDisabled = this.networkDisabled;
            containerSpec.stopSignal = this.stopSignal;
            return containerSpec;
        }
    }
}
