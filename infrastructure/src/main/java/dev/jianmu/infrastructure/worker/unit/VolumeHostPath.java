package dev.jianmu.infrastructure.worker.unit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 主机路径卷定义
 * <p>
 * 属于 infrastructure 模块 worker.unit 子包，定义 Kubernetes HostPath 类型的卷。
 * 包含卷ID、名称、路径和类型。
 * </p>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VolumeHostPath {
    /** 卷ID */
    private String id;
    /** 卷名称 */
    private String name;
    /** 主机路径 */
    private String path;
    /** 卷类型 */
    private String type;
}
