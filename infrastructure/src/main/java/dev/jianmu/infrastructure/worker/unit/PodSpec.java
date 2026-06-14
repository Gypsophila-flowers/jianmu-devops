package dev.jianmu.infrastructure.worker.unit;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Kubernetes Pod 规格定义
 * <p>
 * 属于 infrastructure 模块 worker.unit 子包，定义 Kubernetes Pod 的元数据和调度约束。
 * 包含名称、命名空间、注解、标签、节点选择等配置。
 * </p>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PodSpec {
    /** Pod 名称 */
    private String name;
    /** 命名空间 */
    private String namespace;
    /** Pod 注解 */
    private Map<String, String> annotations;
    /** Pod 标签 */
    private Map<String, String> labels;
    /** 调度到的节点名称 */
    @JsonProperty("node_name")
    private String nodeName;
    /** 节点选择器标签 */
    @JsonProperty("node_selector")
    private Map<String, String> nodeSelector;
    /** 服务账号名称 */
    @JsonProperty("service_account_name")
    private String serviceAccountName;
}
