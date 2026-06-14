package dev.jianmu.infrastructure.worker;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Kubernetes 卷挂载定义
 * <p>
 * 属于 infrastructure 模块 worker 子包，定义 Kubernetes Pod 的卷挂载映射。
 * 包含卷名称、挂载路径、子路径和只读标志。
 * </p>
 */
@Getter
@Setter
@Builder
public class K8sVolumeMount {
    /** 卷名称 */
    private String name;
    /** 挂载路径 */
    private String path;
    /** 子路径 */
    @JsonProperty("sub_path")
    private String subPath;
    /** 是否只读 */
    @JsonProperty("read_only")
    private Boolean readOnly;
}
