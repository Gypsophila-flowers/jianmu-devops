package dev.jianmu.infrastructure.worker;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 卷挂载定义
 * <p>
 * 属于 infrastructure 模块 worker 子包，定义 Docker 容器的卷挂载映射。
 * 包含源路径和目标路径。
 * </p>
 *
 * @author Ethan Liu
 */
@Getter
@Setter
@Builder
public class VolumeMount {
    /** 卷源路径 */
    private String source;
    /** 卷挂载目标路径 */
    private String target;
}
