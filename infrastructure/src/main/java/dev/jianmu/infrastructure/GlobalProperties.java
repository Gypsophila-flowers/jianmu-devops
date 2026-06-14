package dev.jianmu.infrastructure;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * 全局配置属性类
 * <p>
 * 属于 infrastructure 模块根包，绑定以 "jianmu" 为前缀的配置项。
 * 配置全局记录策略、认证模式、Worker 参数、触发队列和链路追踪等。
 * </p>
 *
 * @author Ethan Liu
 */
@Data
@Component
@Validated
@ConfigurationProperties(prefix = "jianmu")
public class GlobalProperties {
    /** 全局配置，包含记录策略 */
    @NotNull
    private Global global = new Global();
    /** 认证模式，默认为只读模式 */
    private String authMode = "readonly";
    /** Worker 配置，包含密钥、镜像仓库和容器参数 */
    private Worker worker = new Worker();
    /** 触发队列配置 */
    private TriggerQueue triggerQueue = new TriggerQueue();

    /**
     * 全局记录策略配置
     * <p>
     * 属于 infrastructure 模块根包，配置记录的最大数量和自动清理策略。
     * </p>
     */
    @Data
    @Component
    @Validated
    public class Global {
        /** 记录策略配置 */
        @NotNull
        private Record record = new Record();

        /**
         * 记录策略配置
         * <p>
         * 控制记录的最大保留数量和是否自动清理。
         * </p>
         */
        @Data
        @Component
        @Validated
        public class Record {
            /** 记录最大保留数量，默认 9999 */
            @NotNull
            private Long max = 9999L;
            /** 是否自动清理记录，默认关闭 */
            @NotNull
            private Boolean autoClean = false;
        }
    }

    /**
     * Worker 配置
     * <p>
     * 配置 Worker 的密钥、镜像仓库地址、Kubernetes 参数和容器参数。
     * </p>
     */
    @Data
    @Component
    @Validated
    public static class Worker {
        /** Worker 通信密钥 */
        @NotBlank
        private String secret;
        /** 镜像仓库配置 */
        private Registry registry = new Registry();
        /** Kubernetes 运行参数配置 */
        private K8s k8s = new K8s();
        /** 容器运行参数配置 */
        private Container container = new Container();
        /**
         * 镜像拉取策略，支持以下值：
         * <ul>
         *   <li>IfNotPresent - 本地不存在时拉取（默认）</li>
         *   <li>Always - 每次都拉取</li>
         *   <li>Never - 从不拉取</li>
         * </ul>
         */
        private String imagePullPolicy = "IfNotPresent";

        /**
         * 镜像仓库配置
         * <p>
         * 配置私有镜像仓库的地址和认证信息。
         * </p>
         */
        @Data
        @Component
        @Validated
        public class Registry{
            /** 镜像仓库地址 */
            private String address;
            /** 镜像仓库用户名 */
            private String username;
            /** 镜像仓库密码 */
            private String password;
        }

        /**
         * Kubernetes 运行参数配置
         * <p>
         * 配置 Kubernetes 环境下的命名空间、占位镜像和保活镜像。
         * </p>
         */
        @Data
        @Component
        @Validated
        public static class K8s {
            /** Kubernetes 命名空间，默认 jianmu */
            private String namespace = "jianmu";
            /** 占位容器镜像地址 */
            private String placeholder = "docker.jianmuhub.com/jianmu/placeholder:0.3";
            /** 保活容器镜像地址 */
            private String keepalive = "docker.jianmuhub.com/library/alpine:3.17.2";
        }

        /**
         * 容器运行参数配置
         * <p>
         * 配置容器的额外 Host 映射。
         * </p>
         */
        @Data
        @Component
        @Validated
        public static class Container {
            /** 额外的 Host 映射列表 */
            private String[] extraHosts;
        }
    }

    /** 是否启用链路追踪，默认开启 */
    @NotNull
    public Boolean trace = true;

    /**
     * 触发队列配置
     * <p>
     * 控制每个项目触发队列的最大长度。
     * </p>
     */
    @Data
    @Component
    @Validated
    public static class TriggerQueue {
        /** 触发队列最大长度，默认 5 */
        @NotNull
        public Integer max = 5;
    }
}
