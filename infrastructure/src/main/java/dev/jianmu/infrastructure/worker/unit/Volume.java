package dev.jianmu.infrastructure.worker.unit;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卷定义
 * <p>
 * 属于 infrastructure 模块 worker.unit 子包，定义 Kubernetes 卷。
 * 支持临时目录（EmptyDir）和主机路径（HostPath）两种类型。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Volume {
    /** 临时目录卷定义 */
    @JsonProperty("temp")
    private VolumeEmptyDir volumeEmptyDir;
    /** 主机路径卷定义 */
    @JsonProperty("host")
    private VolumeHostPath volumeHostPath;
}
