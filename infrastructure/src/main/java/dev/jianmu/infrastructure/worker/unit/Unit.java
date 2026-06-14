package dev.jianmu.infrastructure.worker.unit;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.jianmu.infrastructure.worker.WorkerSecret;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Kubernetes 任务单元定义
 * <p>
 * 属于 infrastructure 模块 worker.unit 子包，定义 Kubernetes 上运行的任务单元。
 * 包含 Pod 规格、卷、密钥和运行器列表，支持运行、创建和删除三种操作类型。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Unit {
    /** 操作类型 */
    private Type type;
    /** Pod 规格 */
    @JsonProperty("pod_spec")
    private PodSpec podSpec;
    /** 卷定义列表 */
    private List<Volume> volumes;
    /** 密钥列表 */
    private List<WorkerSecret> secrets;
    /** 镜像拉取密钥 */
    @JsonProperty("pull_secrets")
    private WorkerSecret pullSecret;
    /** 当前运行器 */
    private Runner current;
    /** 运行器列表 */
    private List<Runner> runners;

    /**
     * 操作类型枚举
     * <p>
     * 定义 Kubernetes 任务单元的操作类型。
     * </p>
     */
    public enum Type {
        /** 运行任务 */
        RUN,
        /** 创建资源 */
        CREATE,
        /** 删除资源 */
        DELETE
    }
}
