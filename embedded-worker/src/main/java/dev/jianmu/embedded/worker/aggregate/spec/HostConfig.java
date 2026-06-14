package dev.jianmu.embedded.worker.aggregate.spec;

import java.util.List;

/**
 * Docker主机配置
 *
 * <p>所属模块：embedded-worker（嵌入式Worker模块）
 *
 * <p>核心功能：定义Docker容器运行时的主机侧配置，主要管理容器的挂载点列表。
 * 对应Docker API中HostConfig的挂载配置部分，使用Builder模式构建实例。
 *
 * @author Ethan Liu
 */
public class HostConfig {
    /** 挂载点列表 */
    private List<Mount> mounts;

    /**
     * 获取挂载点列表
     *
     * @return 挂载点列表
     */
    public List<Mount> getMounts() {
        return mounts;
    }

    /**
     * HostConfig构建器
     *
     * <p>使用Builder模式逐步构建HostConfig实例，支持链式调用。
     */
    public static final class Builder {
        /** 挂载点列表 */
        private List<Mount> mounts;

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
        public static Builder aHostConfig() {
            return new Builder();
        }

        /**
         * 设置挂载点列表
         *
         * @param mounts 挂载点列表
         * @return 当前Builder实例
         */
        public Builder mounts(List<Mount> mounts) {
            this.mounts = mounts;
            return this;
        }

        /**
         * 构建HostConfig实例
         *
         * @return 构建完成的HostConfig实例
         */
        public HostConfig build() {
            HostConfig hostConfig = new HostConfig();
            hostConfig.mounts = this.mounts;
            return hostConfig;
        }
    }
}
