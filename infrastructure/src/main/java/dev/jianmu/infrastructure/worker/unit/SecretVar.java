package dev.jianmu.infrastructure.worker.unit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 密钥变量定义
 * <p>
 * 属于 infrastructure 模块 worker.unit 子包，定义 Kubernetes Secret 变量映射。
 * 包含变量名和环境变量名。
 * </p>
 *
 * @author Daihw
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SecretVar {
    /** 密钥变量名 */
    private String name;
    /** 环境变量名 */
    private String env;
}
