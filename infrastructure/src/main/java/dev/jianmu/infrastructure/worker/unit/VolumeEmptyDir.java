package dev.jianmu.infrastructure.worker.unit;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 空目录卷定义
 * <p>
 * 属于 infrastructure 模块 worker.unit 子包，定义 Kubernetes EmptyDir 类型的卷。
 * 包含卷ID、名称、存储介质和大小限制。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VolumeEmptyDir {
    /** 卷ID */
    private String id;
    /** 卷名称 */
    private String name;
    /** 存储介质类型 */
    private String medium;
    /** 存储大小限制 */
    @JsonProperty("size_limit")
    private Integer sizeLimit;
}
