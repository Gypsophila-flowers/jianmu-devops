package dev.jianmu.infrastructure.worker.unit;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jianmu.infrastructure.worker.K8sVolumeMount;
import dev.jianmu.infrastructure.worker.WorkerSecret;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;

/**
 * Kubernetes 运行器定义
 * <p>
 * 属于 infrastructure 模块 worker.unit 子包，定义 Kubernetes Pod 中单个容器的运行配置。
 * 包含镜像、命令、环境变量、密钥、卷挂载等完整配置。
 * </p>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Runner {
    /** 运行器ID */
    private String id;
    /** 版本号 */
    private Integer version;
    /** 执行命令 */
    private String[] command;
    /** 是否以后台模式运行 */
    private Boolean detach;
    /** 依赖的运行器列表 */
    @JsonProperty("depends_on")
    private String[] dependsOn;
    /** 入口点命令 */
    private String[] entrypoint;
    /** 环境变量 */
    private Map<String, String> envs;
    /** 容器镜像 */
    private String image;
    /** 运行器名称 */
    private String name;
    /** 占位容器镜像 */
    private String placeholder;
    /** 是否以特权模式运行 */
    private Boolean privileged;
    /** 镜像拉取策略 */
    private String pull;
    /** 密钥变量列表 */
    private List<SecretVar> secrets;
    /** 规格密钥列表 */
    @JsonProperty("spec_secrets")
    private List<WorkerSecret> specSecrets;
    /** 运行用户ID */
    private Integer user;
    /** 运行用户组ID */
    private Integer group;
    /** 卷挂载列表 */
    private List<K8sVolumeMount> volumes;
    /** 工作目录 */
    @JsonProperty("working_dir")
    private String workingDir;
    /** 结果文件路径 */
    private String resultFile;

    /**
     * 设置镜像仓库地址，自动将镜像名转换为带仓库地址的完整路径
     *
     * @param registryAddress 镜像仓库地址
     */
    public void setRegistryAddress(String registryAddress) {
        if (ObjectUtils.isEmpty(registryAddress)) {
            return;
        }
        var nameParts = this.image.split("/", 2);
        if (nameParts.length == 1) {
            this.image = String.join("/", registryAddress, "library", this.image);
        }
        if (!nameParts[0].contains(".") && !nameParts[0].contains(":") && !nameParts[0].equals("localhost")) {
            this.image = String.join("/", registryAddress, this.image);
        }
    }
}
