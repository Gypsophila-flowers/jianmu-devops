package dev.jianmu.infrastructure.worker;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 容器规格定义
 * <p>
 * 属于 infrastructure 模块 worker 子包，定义 Docker 容器的完整运行规格。
 * 包含镜像、网络、环境变量、密钥、卷挂载、资源限制等配置。
 * </p>
 *
 * @author Daihw
 */
@Getter
@Setter
@Builder
public class ContainerSpec {
    /** 容器镜像名称 */
    private String image;
    /** 容器网络模式 */
    private String network;
    /** 容器网络列表 */
    private String[] networks;
    /** 容器标签 */
    private Map<String, String> labels;
    /** 工作目录 */
    private String working_dir;
    /** 运行用户 */
    private String user;
    /** Docker 主机地址 */
    private String host;
    /** Docker Socket 路径 */
    private String sock;
    /** 环境变量 */
    private Map<String, String> environment;
    /** 密钥集合 */
    private Set<WorkerSecret> secrets;
    /** 入口点命令 */
    private String[] entrypoint;
    /** 执行命令参数 */
    private String[] args;
    /** 卷挂载列表 */
    private List<VolumeMount> volume_mounts;
    /** 是否以特权模式运行 */
    private Boolean privileged;
    /** 共享内存大小（MB） */
    private Integer shm_size;
    /** DNS 服务器列表 */
    private String[] dns;
    /** DNS 搜索域列表 */
    private String[] dns_search;
    /** 额外 Host 映射列表 */
    private String[] extra_hosts;
    /** CPU 周期 */
    private Integer cpu_period;
    /** CPU 配额 */
    private Integer cpu_quota;
    /** CPU 权重 */
    private Integer cpu_shares;
    /** CPU 亲和性设置 */
    private String[] cpu_set;
    /** 内存交换限制 */
    private Integer memswap_limit;
    /** 内存限制 */
    private Integer mem_limit;
    /** 设备映射列表 */
    private String[] devices;
    /** 是否以后台模式运行 */
    private Boolean detach;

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
